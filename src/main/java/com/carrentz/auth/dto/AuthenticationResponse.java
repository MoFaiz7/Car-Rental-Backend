package com.carrentz.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL) // Don't include null fields in the JSON response
public class AuthenticationResponse {
    // --- NEW: User details for frontend convenience ---
    private Long id;
    private String firstName;
    private String lastName;
    private String role;

    // --- Core authentication tokens ---
    private String accessToken;
    private String refreshToken;

    // --- NEW: Expiration timestamp for the access token (in milliseconds since epoch) ---
    private Long accessTokenExpiresAt;
}

