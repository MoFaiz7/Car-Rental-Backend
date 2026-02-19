package com.carrentz.auth.service;

public interface EmailService {
    void sendOtpEmail(String to, String otp);
}