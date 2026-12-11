package com.pharmacy.management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.pharmacy.management.repository.AppUserRepository;

@Configuration
public class UserDetailsServiceConfig {
    @Bean
    UserDetailsService userDetailsService(AppUserRepository repository, PasswordEncoder encoder) {
        return username -> repository.findByUsername(username)
            .map(user -> User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }
}
