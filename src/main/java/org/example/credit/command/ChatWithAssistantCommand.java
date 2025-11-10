
package org.example.credit.command;

import org.example.credit.model.SearchCriteria;
import org.example.credit.service.AIChatService;
import org.example.credit.service.ConsoleIO;
import org.example.credit.state.AppState;

public class ChatWithAssistantCommand implements Command {
    private final AppState state;
    private final AIChatService ai;
    private final ConsoleIO io = new ConsoleIO();

    public ChatWithAssistantCommand(AppState state, AIChatService ai) {
        this.state = state; this.ai = ai;
    }

    @Override public void execute() {
        System.out.println("Опишіть ваш кредит (напр.: \"200000 грн на 24 місяці до 20% з достроковим погашенням\"):");
        String text = io.readLine();
        SearchCriteria c = ai.parse(text);
        state.setCriteria(c);
        System.out.println("✅ Зчитано параметри: " + c);
    }
}
