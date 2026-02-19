package com.carrentz.vehicle.dto;

import com.carrentz.vehicle.enums.VehicleTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to add or update a vehicle")
public class VehicleRequest {

    @Schema(description = "Vehicle model name", example = "Toyota Camry")
    @NotBlank(message = "Vehicle type name cannot be blank.")
    @Size(min = 3, max = 50, message = "Name must be between 3 and 50 characters.")
    private String name;

    @Schema(description = "Passenger seating capacity", example = "4")
    @NotNull(message = "Capacity cannot be null.")
    @Positive(message = "Capacity must be a positive number.")
    private Integer capacity;

    @Schema(description = "Vehicle category", example = "SEDAN", allowableValues = { "SEDAN", "SUV", "HATCHBACK" })
    @NotNull(message = "Vehicle Type cannot be null.")
    private VehicleTypeEnums vehicleType;

    @Schema(description = "Registration number plate", example = "MH-01-AB-1234")
    @NotBlank(message = "Number plate cannot be blank.")
    @Size(min = 6, max = 15, message = "Number plate must be between 6 and 15 characters.")
    private String numberPlate;

    @Schema(description = "Whether the vehicle is in working condition", example = "true")
    private Boolean serviceable;

    @Schema(description = "Whether the vehicle is currently available for booking", example = "true")
    private Boolean available;
}