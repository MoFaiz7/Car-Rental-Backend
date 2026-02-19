package com.carrentz.auth.config;

import com.carrentz.user.entity.User;
import com.carrentz.auth.model.Role;
import com.carrentz.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class AdminInitializationConfig {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initializeAdmin() {
        return args -> {
            String adminEmail = "admin@email.com";

            if (userRepository.findByUsername(adminEmail).isEmpty()) {
                log.info("--- Admin user not found. Creating default ADMIN. ---");

                User admin = User.builder()
                        .firstName("Bob")
                        .lastName("Elder")
                        .username(adminEmail)
                        .phoneNumber("1234567890")
                        .password(passwordEncoder.encode("Admin@123"))
                        .role(Role.ADMIN)
                        .isEnabled(true) // Admin is enabled by default
                        .build();

                userRepository.save(admin);
                log.info("--- Default ADMIN created successfully. ---");
            } else {
                log.info("--- Admin user already exists. Skipping initialization. ---");
            }
        };
    }
}