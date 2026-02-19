package com.carrentz.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "User login request")
public class LoginRequest {

    @Schema(description = "Email address used during registration", example = "rahul@email.com")
    private String username;

    @Schema(description = "Account password", example = "User@123")
    private String password;
}