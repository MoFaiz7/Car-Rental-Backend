package com.carrentz.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.carrentz.auth.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String username; // This is the email
    private String phoneNumber;
    private Role role;
    @JsonProperty("isEnabled")
    private Boolean enabled;
}
