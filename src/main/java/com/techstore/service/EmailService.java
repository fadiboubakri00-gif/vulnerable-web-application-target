package com.techstore.service;

import org.springframework.stereotype.Service;

/**
 * Email service for sending notifications
 * VULNERABILITY: Email details might leak in logs
 */
 @Service
public class EmailService {

    // VULNERABILITY: Hardcoded SMTP credentials
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_USER = "techstore @example.com";
    private static final String SMTP_PASSWORD = "EmailP @ssw0rd123";
    private static final String SMTP_PORT = "587";

    public void sendOrderConfirmation(String to, String orderNumber) {
        // Simulated email sending
        System.out.println("=== EMAIL SENT ===");
        System.out.println("To: " + to);
        System.out.println("Subject: Order Confirmation - " + orderNumber);
        System.out.println("Using SMTP: " + SMTP_USER + " / " + SMTP_PASSWORD); // VULNERABILITY: Logging credentials
        System.out.println("==================");
    }

    public void sendPasswordReset(String to, String resetToken) {
        // VULNERABILITY: Reset token in logs
        System.out.println("=== PASSWORD RESET EMAIL ===");
        System.out.println("To: " + to);
        System.out.println("Reset Token: " + resetToken); // VULNERABILITY: Sensitive data in logs
        System.out.println("============================");
    }

    public void sendWelcomeEmail(String to, String firstName) {
        System.out.println("=== WELCOME EMAIL ===");
        System.out.println("To: " + to);
        System.out.println("Name: " + firstName);
        System.out.println("=====================");
    }
}