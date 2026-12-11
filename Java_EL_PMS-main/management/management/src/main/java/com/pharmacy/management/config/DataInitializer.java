package com.pharmacy.management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.pharmacy.management.models.AppUser;
import com.pharmacy.management.models.UserRole;
import com.pharmacy.management.repository.AppUserRepository;

@Component
public class DataInitializer implements CommandLineRunner {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final String adminPassword;
    private final String managerPassword;
    private final String pharmacistPassword;

    public DataInitializer(AppUserRepository users, PasswordEncoder encoder,
            @Value("${app.security.admin-password}") String adminPassword,
            @Value("${app.security.manager-password}") String managerPassword,
            @Value("${app.security.pharmacist-password}") String pharmacistPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
        this.managerPassword = managerPassword;
        this.pharmacistPassword = pharmacistPassword;
    }

    @Override
    public void run(String... args) {
        validatePassword("ADMIN_PASSWORD", adminPassword);
        validatePassword("MANAGER_PASSWORD", managerPassword);
        validatePassword("PHARMACIST_PASSWORD", pharmacistPassword);
        createIfMissing("admin", adminPassword, UserRole.ADMINISTRATOR);
        createIfMissing("manager", managerPassword, UserRole.MANAGER);
        createIfMissing("pharmacist", pharmacistPassword, UserRole.PHARMACIST);
    }

    private void validatePassword(String propertyName, String password) {
        if (password == null || password.isBlank() || password.length() < 12) {
            throw new IllegalStateException(propertyName + " must contain at least 12 characters");
        }
    }

    private void createIfMissing(String username, String password, UserRole role) {
        if (users.findByUsername(username).isEmpty()) {
            AppUser user = new AppUser();
            user.setUsername(username);
            user.setPassword(encoder.encode(password));
            user.setRole(role);
            users.save(user);
        }
    }
}
