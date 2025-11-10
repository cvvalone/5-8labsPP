
package org.example.credit.service;

import org.example.credit.model.SearchCriteria;
import org.example.credit.util.Env;
import org.example.credit.util.FileLogger;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AIChatService {
    private static final String API_URL = "https://api.openai.com/v1/chat/completions";
    private final String apiKey;

    public AIChatService() { this.apiKey = Env.get("OPENAI_API_KEY"); }

    public SearchCriteria parse(String text) {
        if (apiKey == null || apiKey.isBlank()) {
            FileLogger.warn(getClass().getSimpleName(), "OPENAI_API_KEY missing; use regex fallback");
            return regexFallback(text);
        }
        try {
            String prompt = """
                Ти — фінансовий асистент. З тексту нижче сформуй JSON рівно з полями:
                { "amount": number, "termMonths": number, "maxRate": number, "earlyRepay": boolean, "lineIncrease": boolean }
                Текст: "%s"
                Якщо якесь поле відсутнє в тексті — постав 0 або false.
                """.formatted(text);

            JSONObject body = new JSONObject()
              .put("model", "gpt-4o-mini")
              .put("messages", new JSONArray().put(new JSONObject()
                .put("role","user")
                .put("content", prompt)));

            HttpRequest req = HttpRequest.newBuilder()
              .uri(URI.create(API_URL))
              .header("Authorization", "Bearer " + apiKey)
              .header("Content-Type", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
              .build();

            HttpResponse<String> res = HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
            String content = new JSONObject(res.body())
              .getJSONArray("choices").getJSONObject(0)
              .getJSONObject("message").getString("content").trim();

            int start = content.indexOf('{');
            int end = content.lastIndexOf('}');
            if (start >= 0 && end > start) content = content.substring(start, end+1);

            JSONObject j = new JSONObject(content);
            SearchCriteria c = new SearchCriteria();
            c.setAmount(j.optDouble("amount", 0));
            c.setTermMonths(j.optInt("termMonths", 0));
            c.setMaxRate(j.optDouble("maxRate", 0));
            c.setNeedEarlyRepay(j.optBoolean("earlyRepay", false));
            c.setNeedLineIncrease(j.optBoolean("lineIncrease", false));
            FileLogger.info(getClass().getSimpleName(), "AI parsed: " + c);
            return c;
        } catch (Exception e) {
            FileLogger.error(getClass().getSimpleName(), "OpenAI failed, fallback regex. " + e.getMessage(), e);
            return regexFallback(text);
        }
    }

    private SearchCriteria regexFallback(String text) {
        SearchCriteria c = new SearchCriteria();
        String t = text.toLowerCase();

        var am = java.util.regex.Pattern.compile("(\\d{4,9})\\s*(uah|грн|ua?h)?").matcher(t);
        if (am.find()) c.setAmount(Double.parseDouble(am.group(1)));

        var mm = java.util.regex.Pattern.compile("(\\d{1,3})\\s*(місяц|month)").matcher(t);
        if (mm.find()) c.setTermMonths(Integer.parseInt(mm.group(1)));

        var rm = java.util.regex.Pattern.compile("(\\d{1,2}(?:\\.\\d+)?)\\s*%").matcher(t);
        if (rm.find()) c.setMaxRate(Double.parseDouble(rm.group(1)));

        c.setNeedEarlyRepay(t.contains("дострок") || t.contains("early"));
        c.setNeedLineIncrease(t.contains("ліні") || t.contains("line"));

        FileLogger.info(getClass().getSimpleName(), "Regex parsed: " + c);
        return c;
    }
}
