package com.carrentz.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request to update user profile")
public class UserRequest {

    @Schema(description = "User's first name", example = "Rahul")
    @NotBlank(message = "First name cannot be blank")
    private String firstName;

    @Schema(description = "User's last name", example = "Sharma")
    @NotBlank(message = "Last name cannot be blank")
    private String lastName;

    @Schema(description = "Email address", example = "rahul@email.com")
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(description = "Indian mobile number with +91 prefix", example = "+919876543210")
    @NotBlank(message = "Phone number cannot be blank")
    @Pattern(regexp = "^\\+91[6-9][0-9]{9}$", message = "Phone number must start with +91 and be a valid 10-digit Indian mobile number")
    private String phoneNumber;

    @Schema(description = "Account password", example = "User@123")
    @NotBlank(message = "Password cannot be blank")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;
}