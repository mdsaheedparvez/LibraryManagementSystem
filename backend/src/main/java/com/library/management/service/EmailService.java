package com.library.management.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.internet.MimeMessage;
import java.util.Map;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    public EmailService(JavaMailSender mailSender, SpringTemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Async
    public void sendSimpleEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    @Async
    public void sendTemplatedEmail(String to, String subject, String templateName, Map<String, Object> variables) {
        try {
            Context context = new Context();
            context.setVariables(variables);
            String htmlContent = templateEngine.process(templateName, context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Templated email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send templated email to {}: {}", to, e.getMessage());
        }
    }

    @Async
    public void sendDueDateReminder(String to, String userName, String bookTitle, String dueDate) {
        String subject = "Reminder: Book Due Date Approaching";
        String body = String.format(
                "Dear %s,\n\nThis is a reminder that the book \"%s\" is due on %s. " +
                        "Please return it on time to avoid late fees.\n\nThank you,\nLibrary Management System",
                userName, bookTitle, dueDate);
        sendSimpleEmail(to, subject, body);
    }

    @Async
    public void sendBookAvailableNotification(String to, String userName, String bookTitle) {
        String subject = "Book Available: " + bookTitle;
        String body = String.format(
                "Dear %s,\n\nThe book \"%s\" that you reserved is now available. " +
                        "Please collect it from the library within 3 days.\n\nThank you,\nLibrary Management System",
                userName, bookTitle);
        sendSimpleEmail(to, subject, body);
    }

    @Async
    public void sendFineNotification(String to, String userName, String bookTitle, String amount) {
        String subject = "Fine Notification";
        String body = String.format(
                "Dear %s,\n\nA fine of $%s has been applied for the overdue book \"%s\". " +
                        "Please pay the fine at the library counter.\n\nThank you,\nLibrary Management System",
                userName, amount, bookTitle);
        sendSimpleEmail(to, subject, body);
    }
}
