package com.pharmacy.management;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.pharmacy.management.DTO.AlertResponse;
import com.pharmacy.management.services.AlertNotificationService;
import com.pharmacy.management.services.AuditService;
import com.pharmacy.management.services.PharmacyService;

class AlertNotificationServiceTests {
    @Test
    void sendsAutomaticAlertsWhenEmailNotificationsAreEnabled() {
        PharmacyService pharmacyService = mock(PharmacyService.class);
        AuditService auditService = mock(AuditService.class);
        JavaMailSender mailSender = mock(JavaMailSender.class);
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(pharmacyService.alerts()).thenReturn(List.of(
            new AlertResponse("LOW_STOCK", "Only 2 units remain", 1, "Test medicine")));
        when(provider.getIfAvailable()).thenReturn(mailSender);

        AlertNotificationService service = new AlertNotificationService(
            pharmacyService, auditService, provider, true, "manager@example.com");
        service.generateAutomaticAlerts();

        verify(auditService).record("AUTOMATIC_ALERTS", "1 stock alerts generated");
        verify(mailSender).send(any(SimpleMailMessage.class));
    }

    @Test
    void failsClearlyWhenEmailNotificationsAreEnabledWithoutAMailService() {
        PharmacyService pharmacyService = mock(PharmacyService.class);
        AuditService auditService = mock(AuditService.class);
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(pharmacyService.alerts()).thenReturn(List.of(
            new AlertResponse("EXPIRED", "Stock has expired", 1, "Test medicine")));

        AlertNotificationService service = new AlertNotificationService(
            pharmacyService, auditService, provider, true, "manager@example.com");

        assertThatThrownBy(service::generateAutomaticAlerts)
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Mail service is required when alert email is enabled");
    }
}
