package com.carrentz.pricing.client.impl;

import com.notificationapi.NotificationApi;
import com.notificationapi.model.*;
import com.carrentz.pricing.client.model.NotificationContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NotificationServiceImpl {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    private final NotificationApi api;

    // Constructor: Initialize API once with credentials
    public NotificationServiceImpl(String clientId, String clientSecret) {
        this.api = new NotificationApi(clientId, clientSecret);
    }

    /**
     * Generic method to send notifications
     * @param email User's email address
     * @param phoneNumber User's phone number (Must include country code, e.g., "+919876543210")
     * @param content The content object containing subject, body, sms, and template ID
     * @return The API response string
     */
    public String sendNotification(String email, String phoneNumber, NotificationContent content) {
        try {
            // 1. Create User
            // Note: Ensure phoneNumber implies the country code or is pre-formatted
            User user = new User(email)
                    .setEmail(email)
                    .setNumber(phoneNumber);

            // 2. Configure Email Options
            EmailOptions emailOptions = new EmailOptions()
                    .setSubject(content.getEmailSubject())
                    .setHtml(content.getEmailHtmlBody());

            // 3. Configure SMS Options
            SmsOptions smsOptions = new SmsOptions()
                    .setMessage(content.getSmsMessage());

            // 4. Build Request
            NotificationRequest request = new NotificationRequest(content.getTemplateId(), user)
                    .setEmail(emailOptions)
                    .setSms(smsOptions);

            logger.info("Sending notification [{}] to email: {}", content.getTemplateId(), email);

            // 5. Send
            // Note: The library call is synchronous. Consider making this async in the future.
            String response = api.send(request);

            logger.info("Notification response: {}", response);
            return response;

        } catch (Exception e) {
            logger.error("Failed to send notification", e);
            throw new RuntimeException("Notification service failed: " + e.getMessage());
        }
    }
}