package com.carrentz.pricing.client.model;

public class NotificationContent {
    private String templateId; // e.g., "booking_process"
    private String emailSubject;
    private String emailHtmlBody;
    private String smsMessage;

    // Constructor
    public NotificationContent(String templateId, String emailSubject, String emailHtmlBody, String smsMessage) {
        this.templateId = templateId;
        this.emailSubject = emailSubject;
        this.emailHtmlBody = emailHtmlBody;
        this.smsMessage = smsMessage;
    }

    // Getters
    public String getTemplateId() { return templateId; }
    public String getEmailSubject() { return emailSubject; }
    public String getEmailHtmlBody() { return emailHtmlBody; }
    public String getSmsMessage() { return smsMessage; }
}