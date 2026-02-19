package com.carrentz.auth.repository;

import com.carrentz.auth.entity.EmailOtp;
import com.carrentz.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {

    Optional<EmailOtp> findByUser(User user);

    Optional<EmailOtp> findByOtpAndUser_Username(String otp, String username);
}