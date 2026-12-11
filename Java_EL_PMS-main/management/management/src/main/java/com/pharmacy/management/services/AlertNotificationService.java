package com.pharmacy.management.services;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.pharmacy.management.DTO.AlertResponse;

@Service
public class AlertNotificationService {
    private final PharmacyService pharmacyService;
    private final AuditService auditService;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean emailEnabled;
    private final String recipient;

    public AlertNotificationService(PharmacyService pharmacyService, AuditService auditService,
            ObjectProvider<JavaMailSender> mailSender,
            @Value("${app.alerts.email-enabled:false}") boolean emailEnabled,
            @Value("${app.alerts.email-recipient:}") String recipient) {
        this.pharmacyService = pharmacyService;
        this.auditService = auditService;
        this.mailSender = mailSender;
        this.emailEnabled = emailEnabled;
        this.recipient = recipient;
    }

    @Scheduled(fixedDelayString = "${app.alerts.delay-ms:3600000}")
    public void generateAutomaticAlerts() {
        List<AlertResponse> alerts = pharmacyService.alerts();
        if (alerts.isEmpty()) {
            return;
        }

        auditService.record("AUTOMATIC_ALERTS", alerts.size() + " stock alerts generated");
        if (emailEnabled) {
            if (recipient == null || recipient.isBlank()) {
                throw new IllegalStateException("ALERT_EMAIL_RECIPIENT is required when alerts are enabled");
            }
            JavaMailSender sender = mailSender.getIfAvailable();
            if (sender == null) {
                throw new IllegalStateException("Mail service is required when alert email is enabled");
            }
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipient);
            message.setSubject("PharmaPlus stock alerts");
            message.setText(buildMessage(alerts));
            sender.send(message);
        }
    }

    private String buildMessage(List<AlertResponse> alerts) {
        StringBuilder body = new StringBuilder("The following stock alerts require attention:\n\n");
        alerts.forEach(alert -> body.append("- ")
            .append(alert.type()).append(": ").append(alert.drugName())
            .append(" - ").append(alert.message()).append('\n'));
        return body.toString();
    }
}
