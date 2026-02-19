package com.carrentz.auth.service;

import com.carrentz.auth.dto.*; // --- MODIFICATION: Import ---
import com.carrentz.auth.dto.AuthenticationResponse;
import com.carrentz.auth.dto.RegistrationResponse;

public interface AuthenticationService {
    RegistrationResponse register(RegisterRequest request);

    AuthenticationResponse login(LoginRequest request);

    AuthenticationResponse refreshToken(RefreshTokenRequest request);

    AuthenticationResponse verifyEmailOtp(VerifyOtpRequest request);

    RegistrationResponse requestOtp(OtpRequest request);

    AuthenticationResponse verifyLoginOtp(LoginOtpRequest request);

    RegistrationResponse resetPassword(PasswordResetRequest request);

}
