package com.it_tola.loan_origination_system.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpEmailSender {
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.username:no-reply@localhost}")
    private String fromAddress;

    public void sendLoginOtp(String recipient, String otp, long expiryMinutes) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new IllegalStateException("Configure SMTP with SPRING_MAIL_HOST to send account recovery OTPs");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(recipient);
        message.setSubject("Loan Origination System account verification");
        message.setText("Your verification code is " + otp + ". It expires in " + expiryMinutes + " minutes.");
        mailSender.send(message);
    }
}