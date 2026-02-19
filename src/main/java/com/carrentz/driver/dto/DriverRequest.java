package com.carrentz.driver.dto;

import com.opencsv.bean.CsvDate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to add or update a driver")
public class DriverRequest {

    @Schema(description = "Driver's first name", example = "Rajesh")
    @NotBlank(message = "First name cannot be blank.")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters.")
    private String firstName;

    @Schema(description = "Driver's last name", example = "Verma")
    @NotBlank(message = "Last name cannot be blank.")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters.")
    private String lastName;

    @Schema(description = "Driving license number", example = "MH-DL-2019-001234")
    @NotBlank(message = "License number cannot be blank.")
    @Size(min = 5, max = 20, message = "License number must be between 5 and 20 characters.")
    private String licenseNumber;

    @Schema(description = "Date of birth (yyyy-MM-dd)", example = "1990-05-15", type = "string", format = "date")
    @NotNull(message = "Date of birth cannot be null.")
    @Past(message = "Date of birth must be in the past.")
    @CsvDate("yyyy-MM-dd")
    private LocalDate dob;

    @Schema(description = "Contact phone number", example = "+919988776601")
    @NotBlank(message = "Contact number cannot be blank.")
    @Pattern(regexp = "^\\+?[0-9. ()-]{7,20}$", message = "Invalid contact number format.")
    private String contactNumber;

    @Schema(description = "Residential address", example = "45, MG Road, Andheri West, Mumbai")
    @NotBlank(message = "Address cannot be blank.")
    @Size(min = 10, max = 255, message = "Address must be between 10 and 255 characters.")
    private String address;

    @Schema(description = "Whether the driver is fit for service", example = "true")
    private Boolean serviceable;

    @Schema(description = "Whether the driver is currently available", example = "true")
    private Boolean available;
}
