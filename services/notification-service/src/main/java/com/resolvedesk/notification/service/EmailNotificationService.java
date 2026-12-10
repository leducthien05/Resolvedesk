package com.resolvedesk.notification.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {
    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String from;
    private final String fallbackRecipient;

    public EmailNotificationService(JavaMailSender mailSender,
            @Value("${notification.email.enabled}") boolean enabled,
            @Value("${notification.email.from}") String from,
            @Value("${notification.email.fallback-recipient}") String fallbackRecipient) {
        this.mailSender = mailSender; this.enabled = enabled; this.from = from; this.fallbackRecipient = fallbackRecipient;
    }

    // Local Mailpit catches this email; production replaces the SMTP values in .env.
    public void send(String subject, String body) {
        if (!enabled) return;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from); message.setTo(fallbackRecipient); message.setSubject(subject); message.setText(body);
        mailSender.send(message);
    }
}
