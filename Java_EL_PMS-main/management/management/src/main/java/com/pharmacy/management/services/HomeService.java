package com.pharmacy.management.services;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class HomeService {
	@Autowired(required = false)
    private JavaMailSender emailSender;
	public void sendEmail(String to, String subject, String body) {
        if (emailSender == null) {
            throw new IllegalStateException("Email is not configured");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        emailSender.send(message);
    }
}
