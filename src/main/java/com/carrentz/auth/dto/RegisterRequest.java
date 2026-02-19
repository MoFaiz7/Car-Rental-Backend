package com.carrentz.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "User registration request")
public class RegisterRequest {

        @Schema(description = "User's first name", example = "Rahul")
        @NotBlank(message = "First name cannot be blank")
        private String firstName;

        @Schema(description = "User's last name", example = "Sharma")
        @NotBlank(message = "Last name cannot be blank")
        private String lastName;

        @Schema(description = "Email address (used as username for login)", example = "rahul@email.com")
        @NotBlank(message = "Email (username) cannot be blank")
        @Email(message = "Invalid email format")
        private String username; // email

        @Schema(description = "Indian mobile number with +91 prefix", example = "+919876543210")
        @NotBlank(message = "Phone number cannot be blank")
        @Pattern(regexp = "^\\+91[6-9][0-9]{9}$", message = "Phone number must start with +91 and be a valid 10-digit Indian mobile number")
        private String phoneNumber;

        @Schema(description = "Password (min 6 chars, must include uppercase, lowercase, digit, special char)", example = "User@123")
        @NotBlank(message = "Password cannot be blank")
        @Size(min = 6, message = "Password must be at least 6 characters long")
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).+$", message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character")
        private String password;
}