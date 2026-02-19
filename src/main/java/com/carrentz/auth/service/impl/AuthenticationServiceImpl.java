package com.carrentz.auth.service.impl;

import com.carrentz.auth.dto.*;
import com.carrentz.auth.dto.AuthenticationResponse;
import com.carrentz.auth.dto.RegistrationResponse;
import com.carrentz.auth.entity.EmailOtp;
import com.carrentz.user.entity.User;
import com.carrentz.common.exception.DuplicateResourceException;
import com.carrentz.common.exception.InvalidRequestException;
import com.carrentz.common.exception.ResourceNotFoundException;
import com.carrentz.auth.model.RefreshToken;
import com.carrentz.auth.model.Role;
import com.carrentz.auth.repository.EmailOtpRepository;
import com.carrentz.user.repository.UserRepository;
import com.carrentz.auth.security.JwtService;
import com.carrentz.auth.service.AuthenticationService;
import com.carrentz.auth.service.EmailService;
import com.carrentz.auth.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final EmailOtpRepository emailOtpRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public RegistrationResponse register(RegisterRequest request) {
        var existingUserOpt = userRepository.findByUsername(request.getUsername());

        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            if (existingUser.isEnabled()) {
                throw new DuplicateResourceException("User with email '" + request.getUsername() + "' already exists.");
            } else {
                String otp = generateOtp();
                saveAndSendOtp(existingUser, otp);
                return new RegistrationResponse("Account already registered. A new verification OTP has been sent to your email.");
            }
        }

        var user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .username(request.getUsername())
                .phoneNumber(request.getPhoneNumber()) // --- FIX 1: Added Phone Number mapping ---
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER) // --- FIX 2: Security fix. Force USER role. ---
                .isEnabled(false)
                .build();
        User savedUser = userRepository.save(user);

        String otp = generateOtp();
        saveAndSendOtp(savedUser, otp);

        return new RegistrationResponse("Registration successful. Please check your email for the OTP.");
    }

    // --- MODIFICATION: Refactored to use helper ---
    @Override
    @Transactional
    public AuthenticationResponse verifyEmailOtp(VerifyOtpRequest request) {
        // Find and validate the OTP
        EmailOtp emailOtp = findAndValidateOtp(request.getEmail(), request.getOtp());
        User user = emailOtp.getUser();

        // Specific check for this flow: user must NOT be enabled
        if (user.isEnabled()) {
            throw new InvalidRequestException("Account is already verified.");
        }

        // Verification successful: enable user
        user.setEnabled(true);
        userRepository.save(user);

        // Clean up the used OTP
        emailOtpRepository.delete(emailOtp);

        // Generate and return tokens
        return buildAuthenticationResponse(user);
    }

    // --- MODIFICATION: Added new methods ---

    @Override
    @Transactional
    public RegistrationResponse requestOtp(OtpRequest request) {
        User user = userRepository.findByUsername(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + request.getEmail()));

        // Specific check for this flow: user MUST be enabled
        if (!user.isEnabled()) {
            throw new InvalidRequestException("Account is not verified. Please verify your account first.");
        }

        // Generate, save, and send OTP
        String otp = generateOtp();
        saveAndSendOtp(user, otp);

        return new RegistrationResponse("OTP has been sent to your email.");
    }

    @Override
    @Transactional
    public AuthenticationResponse verifyLoginOtp(LoginOtpRequest request) {
        // Find and validate the OTP
        EmailOtp emailOtp = findAndValidateOtp(request.getEmail(), request.getOtp());
        User user = emailOtp.getUser();

        // Specific check for this flow: user MUST be enabled
        if (!user.isEnabled()) {
            throw new InvalidRequestException("Account is not verified.");
        }

        // Clean up the used OTP
        emailOtpRepository.delete(emailOtp);

        // Login successful: Generate and return tokens
        return buildAuthenticationResponse(user);
    }

    @Override
    @Transactional
    public RegistrationResponse resetPassword(PasswordResetRequest request) {
        // Find and validate the OTP
        EmailOtp emailOtp = findAndValidateOtp(request.getEmail(), request.getOtp());
        User user = emailOtp.getUser();

        // Specific check for this flow: user MUST be enabled
        if (!user.isEnabled()) {
            throw new InvalidRequestException("Account is not verified. Cannot reset password.");
        }

        // Reset password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Clean up the used OTP
        emailOtpRepository.delete(emailOtp);

        return new RegistrationResponse("Password has been reset successfully.");
    }

    // --- END MODIFICATION ---


    @Override
    @Transactional
    public AuthenticationResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (DisabledException e) {
            throw new InvalidRequestException("Account is not verified. Please check your email for the verification OTP.");
        } catch (BadCredentialsException e) {
            throw new InvalidRequestException("Invalid username or password.");
        }

        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found after authentication."));

        return buildAuthenticationResponse(user);
    }

    @Override
    public AuthenticationResponse refreshToken(RefreshTokenRequest request) {
        return refreshTokenService.findByToken(request.getToken())
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    if (!user.isEnabled()) {
                        throw new InvalidRequestException("User account is not enabled.");
                    }

                    String accessToken = jwtService.generateToken(user);
                    long expiresAt = System.currentTimeMillis() + jwtService.getExpirationTime();

                    return AuthenticationResponse.builder()
                            .accessToken(accessToken)
                            .refreshToken(request.getToken())
                            .accessTokenExpiresAt(expiresAt)
                            .id(user.getId())
                            .firstName(user.getFirstName())
                            .lastName(user.getLastName())
                            .role(user.getRole().toString())
                            .build();
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in the database!"));
    }

    private AuthenticationResponse buildAuthenticationResponse(User user) {
        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getUsername());
        long expiresAt = System.currentTimeMillis() + jwtService.getExpirationTime();

        return AuthenticationResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole().toString())
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .accessTokenExpiresAt(expiresAt)
                .build();
    }

    private void saveAndSendOtp(User user, String otp) {
        emailOtpRepository.findByUser(user).ifPresent(emailOtpRepository::delete);

        EmailOtp emailOtp = EmailOtp.builder()
                .user(user)
                .otp(otp)
                .expiryDate(Instant.now().plusSeconds(600)) // 10 minutes
                .build();
        emailOtpRepository.save(emailOtp);

        emailService.sendOtpEmail(user.getUsername(), otp);
    }

    private String generateOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }

    private EmailOtp findAndValidateOtp(String email, String otp) {
        User user = userRepository.findByUsername(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        EmailOtp emailOtp = emailOtpRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("No OTP found for this user. Please request one."));

        if (emailOtp.getExpiryDate().isBefore(Instant.now())) {
            emailOtpRepository.delete(emailOtp);
            throw new InvalidRequestException("OTP has expired. Please request a new one.");
        }

        if (!emailOtp.getOtp().equals(otp)) {
            throw new InvalidRequestException("Invalid OTP.");
        }

        return emailOtp;
    }
}