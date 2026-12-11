package com.pharmacy.management.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class NavigationAdvice {
    @ModelAttribute("activePage")
    public String activePage(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.startsWith("/stock")) {
            return "stock";
        }
        if (path.startsWith("/supplier") && !path.startsWith("/supplier/home")) {
            return "supplier";
        }
        if (path.startsWith("/invoice")) {
            return "bill";
        }
        if (path.startsWith("/expert")) {
            return "expert";
        }
        if (path.startsWith("/info")) {
            return "info";
        }
        return "home";
    }
}
