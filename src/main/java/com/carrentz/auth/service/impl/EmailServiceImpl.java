package com.carrentz.auth.service.impl;

import com.carrentz.common.exception.EmailSendingException;
import com.carrentz.auth.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendOtpEmail(String to, String otp) {
        log.info("Attempting to send OTP email to: {}", to);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("Verify Your Account - CarRentz");
            message.setText("Your One-Time Password (OTP) is: " + otp + "\n\nThis OTP is valid for 10 minutes.");

            mailSender.send(message);

            log.info("Verification email sent successfully to {}", to);

        } catch (MailException e) {
            // Catch Spring's specific MailException
            log.error("Failed to send email to {}. Error: {}", to, e.getMessage(), e);

            // Throw our custom runtime exception.
            // This will be caught by the GlobalExceptionHandler.
            // Most importantly, it will cause the @Transactional method in
            // AuthenticationServiceImpl to ROLL BACK, preventing a user from
            // being saved without a successful email send.
            throw new EmailSendingException("Failed to send verification email. Please try again later.", e);
        }
    }
}
