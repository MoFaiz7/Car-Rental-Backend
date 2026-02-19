package com.carrentz.auth.repository;

import com.carrentz.auth.model.TokenDenyList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;

public interface TokenDenyListRepository extends JpaRepository<TokenDenyList, Long> {

    boolean existsByJti(String jti);

    void deleteByExpiryDateBefore(Instant now);
}

