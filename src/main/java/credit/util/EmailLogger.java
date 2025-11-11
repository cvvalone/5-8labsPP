package credit.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.util.Properties;

public class EmailLogger {

    // ⚙️ Головний метод — викликається коли виникає критична помилка
    public static void sendCriticalLog(String subject, String messageBody) {
        final String from = "pavlo.pryimuk.oi.2025@lpnu.ua";
        final String password = Env.get("EMAIL_PASSWORD");
        final String to = "pryimuk.dev@gmail.com";

        // SMTP-параметри Gmail
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
            }
        });

        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            msg.setSubject("⚠️ Critical log: " + subject);
            msg.setText(messageBody);

            Transport.send(msg);
            System.out.println("📧 Critical log email sent successfully.");

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
