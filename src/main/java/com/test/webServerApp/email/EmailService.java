package com.test.webServerApp.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class EmailService {

    private final JavaMailSender emailSender;
    private final SpringTemplateEngine templateEngine;
    private final String from;

    public EmailService(JavaMailSender emailSender,
            SpringTemplateEngine templateEngine,
            @Value("${app.smtp.from}") String from) {
        this.emailSender = emailSender;
        this.from = from;
        this.templateEngine = templateEngine;
    }

    public void sendEmail(Email email) throws MessagingException {
        MimeMessage message = emailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(email.to());

        if (email.cc() != null && email.cc().length > 0) {
            helper.setCc(email.cc());
        }

        helper.setSubject(email.subject());
        helper.setText(generateEmail(email), true);

        emailSender.send(message);
    }

    public String generateEmail(Email email) {
        Context context = new Context();
        return templateEngine.process("email/email", context);
    }

}
