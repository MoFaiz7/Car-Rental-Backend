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
@Schema(description = "Refresh an expired access token")
public class RefreshTokenRequest {

    @Schema(description = "Refresh token received during login", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;
}