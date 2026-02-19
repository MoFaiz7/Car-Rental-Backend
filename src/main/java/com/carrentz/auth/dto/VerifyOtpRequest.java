package com.carrentz.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Verify OTP received via email")
public class VerifyOtpRequest {

    @Schema(description = "Email address where OTP was sent", example = "rahul@email.com")
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(description = "6-digit OTP received via email", example = "482910")
    @NotBlank(message = "OTP cannot be blank")
    private String otp;
}