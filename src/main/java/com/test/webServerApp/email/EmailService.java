package com.test.webServerApp.email;

import com.test.webServerApp.config.NotificationConfig;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Arrays;

@Service
@AllArgsConstructor
public class EmailService {

    private final JavaMailSender emailSender;
    private final SpringTemplateEngine templateEngine;
    private final NotificationConfig notificationConfig;

    public void sendNotificationEmail() throws MessagingException {
        MimeMessage message = emailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(notificationConfig.from());
        helper.setBcc(formatBcc(notificationConfig.bcc()));
        helper.setSubject(notificationConfig.subject());
        helper.setText(generateEmail(), true);

        emailSender.send(message);
    }

    public String generateEmail() {
        Context context = new Context();
        return templateEngine.process("email/email", context);
    }

    public String[] formatBcc(String bcc) {
        return Arrays.stream(bcc.split(","))
                .map(String::trim)
                .toArray(String[]::new);
    }

}
