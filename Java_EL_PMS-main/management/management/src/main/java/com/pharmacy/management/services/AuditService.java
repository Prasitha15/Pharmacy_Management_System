package com.pharmacy.management.services;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.pharmacy.management.models.AuditLog;
import com.pharmacy.management.repository.AuditLogRepository;

@Service
public class AuditService {
    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void record(String action, String details) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication == null ? "system" : authentication.getName();
        repository.save(new AuditLog(username, action, details));
    }

    public List<AuditLog> recent() {
        return repository.findTop100ByOrderByCreatedAtDesc();
    }
}
