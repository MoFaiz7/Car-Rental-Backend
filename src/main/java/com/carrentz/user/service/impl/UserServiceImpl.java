package com.carrentz.user.service.impl;

import com.carrentz.user.dto.UserRequest;
import com.carrentz.user.dto.UserResponse;
import com.carrentz.user.entity.User;
import com.carrentz.common.exception.DuplicateResourceException;
import com.carrentz.common.exception.ResourceNotFoundException;
import com.carrentz.user.mapper.UserMapper;
import com.carrentz.user.repository.UserRepository;
import com.carrentz.user.service.UserService;
import com.carrentz.user.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserSpecification userSpecification;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest userRequest) {
        if (userRepository.findByUsername(userRequest.getEmail()).isPresent()) {
            throw new DuplicateResourceException("User with email '" + userRequest.getEmail() + "' already exists.");
        }

        User user = userMapper.toEntity(userRequest);
        // Always encode the password for new users
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        // Note: Role assignment should be handled here based on business logic
        // For now, it will be null unless set in the mapper or request DTO

        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable, String searchTerm) {
        Specification<User> spec = userSpecification.searchByTerm(searchTerm);
        Page<User> userPage = userRepository.findAll(spec, pageable);
        return userPage.map(userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = findUserById(userId);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long userId, UserRequest userRequest) {
        User existingUser = findUserById(userId);

        // Check for email duplication if the email is being changed
        if (userRequest.getEmail() != null && !userRequest.getEmail().equals(existingUser.getUsername())) {
            userRepository.findByUsername(userRequest.getEmail()).ifPresent(u -> {
                throw new DuplicateResourceException("Another user with email '" + userRequest.getEmail() + "' already exists.");
            });
        }

        userMapper.updateEntityFromRequest(userRequest, existingUser);

        // Only update the password if a new one is provided in the request
        if (userRequest.getPassword() != null && !userRequest.getPassword().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        User updatedUser = userRepository.save(existingUser);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        userRepository.deleteById(userId);
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
