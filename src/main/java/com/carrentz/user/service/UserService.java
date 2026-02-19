package com.carrentz.user.service;

import com.carrentz.user.dto.UserRequest;
import com.carrentz.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponse createUser(UserRequest userRequest);
    Page<UserResponse> getAllUsers(Pageable pageable, String searchTerm);
    UserResponse getUserById(Long userId);
    UserResponse updateUser(Long userId, UserRequest userRequest);
    void deleteUser(Long userId);
}
