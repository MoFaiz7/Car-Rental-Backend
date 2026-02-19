package com.carrentz.auth.repository;

import com.carrentz.user.entity.User;
import com.carrentz.auth.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    Optional<RefreshToken> findByUser(User user);

    // --- NEW: Method to delete a token by user entity ---
    void deleteByUser(User user);
}

