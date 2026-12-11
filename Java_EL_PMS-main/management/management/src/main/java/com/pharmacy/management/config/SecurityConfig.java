package com.pharmacy.management.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/stock/login", "/css/**", "/js/**", "/actuator/health").permitAll()
                .requestMatchers("/api/admin/**", "/api/audit/**").hasRole("ADMINISTRATOR")
                .requestMatchers("/api/reports/**", "/api/suppliers/performance").hasAnyRole("MANAGER", "ADMINISTRATOR")
                .requestMatchers("/api/**").hasAnyRole("PHARMACIST", "MANAGER", "ADMINISTRATOR")
                .requestMatchers("/supplier/**").hasAnyRole("MANAGER", "ADMINISTRATOR")
                .requestMatchers("/stock/**", "/dashboard").authenticated()
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/supplier/home", true)
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
