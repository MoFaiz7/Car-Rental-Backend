package com.carrentz.user.repository;

import com.carrentz.user.entity.User;
import com.carrentz.auth.model.Role; // --- ADDED IMPORT ---
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByUsername(String username);

    // --- NEW METHOD: To check if any user with a specific role exists ---
    boolean existsByRole(Role role);
}

