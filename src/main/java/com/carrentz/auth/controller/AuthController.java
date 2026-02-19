package com.carrentz.auth.controller;

import com.carrentz.auth.dto.*; // --- MODIFICATION: Import ---
import com.carrentz.auth.dto.AuthenticationResponse;
import com.carrentz.auth.dto.RegistrationResponse;
import com.carrentz.auth.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authenticationService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthenticationResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(authenticationService.verifyEmailOtp(request));
    }

    // --- MODIFICATION: Added new endpoints ---

    /**
     * Request an OTP for a verified, existing user (for login or password reset).
     */
    @PostMapping("/request-otp")
    public ResponseEntity<RegistrationResponse> requestOtp(@Valid @RequestBody OtpRequest request) {
        return ResponseEntity.ok(authenticationService.requestOtp(request));
    }

    /**
     * Verify an OTP and log in.
     */
    @PostMapping("/verify-login-otp")
    public ResponseEntity<AuthenticationResponse> verifyLoginOtp(@Valid @RequestBody LoginOtpRequest request) {
        return ResponseEntity.ok(authenticationService.verifyLoginOtp(request));
    }

    /**
     * Reset password using a valid OTP.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<RegistrationResponse> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        return ResponseEntity.ok(authenticationService.resetPassword(request));
    }

    // --- END MODIFICATION ---

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authenticationService.refreshToken(request));
    }
}
