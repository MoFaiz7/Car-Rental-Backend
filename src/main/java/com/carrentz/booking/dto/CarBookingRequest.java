package com.carrentz.booking.dto;

import com.carrentz.vehicle.enums.VehicleTypeEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Request to create a car booking (point-to-point)")
public class CarBookingRequest {

    @Schema(description = "Name of the passenger", example = "Rahul Sharma")
    @NotBlank(message = "Passenger name cannot be blank.")
    private String passengerName;

    @Schema(description = "Passenger's mobile number", example = "+919876543210")
    @NotBlank(message = "Passenger mobile number cannot be blank.")
    @Pattern(regexp = "^\\+?[0-9. ()-]{7,20}$", message = "Invalid mobile number format.")
    private String passengerMobileNumber;

    @Schema(description = "Booking category (e.g., local, outstation)", example = "local")
    @NotBlank(message = "Booking category cannot be blank.")
    private String bookingCategory;

    @Schema(description = "Pickup latitude (Mumbai CST)", example = "18.9398")
    @NotNull(message = "Pickup latitude cannot be null")
    @Min(value = -90, message = "Latitude must be between -90 and 90")
    @Max(value = 90, message = "Latitude must be between -90 and 90")
    private Double pickupLat;

    @Schema(description = "Pickup longitude (Mumbai CST)", example = "72.8355")
    @NotNull(message = "Pickup longitude cannot be null")
    @Min(value = -180, message = "Longitude must be between -180 and 180")
    @Max(value = 180, message = "Longitude must be between -180 and 180")
    private Double pickupLng;

    @Schema(description = "Human-readable pickup location", example = "Mumbai CST, Fort, Mumbai")
    @NotBlank(message = "Pickup address cannot be blank")
    private String pickupAddress;

    @Schema(description = "Drop-off latitude (Bandra)", example = "19.0596")
    @NotNull(message = "Drop latitude cannot be null")
    @Min(value = -90, message = "Latitude must be between -90 and 90")
    @Max(value = 90, message = "Latitude must be between -90 and 90")
    private Double dropLat;

    @Schema(description = "Drop-off longitude (Bandra)", example = "72.8295")
    @NotNull(message = "Drop longitude cannot be null")
    @Min(value = -180, message = "Longitude must be between -180 and 180")
    @Max(value = 180, message = "Longitude must be between -180 and 180")
    private Double dropLng;

    @Schema(description = "Human-readable drop-off location", example = "Bandra Station, Bandra West, Mumbai")
    @NotBlank(message = "Drop address cannot be blank")
    private String dropAddress;

    @Schema(description = "Type of vehicle requested", example = "SEDAN", allowableValues = { "SEDAN", "SUV",
            "HATCHBACK" })
    @NotNull(message = "Vehicle type cannot be null.")
    private VehicleTypeEnums vehicleType;

    @Schema(description = "Scheduled pickup time (null for immediate booking)", example = "2026-03-01T10:30:00", type = "string", format = "date-time")
    @Future(message = "Scheduled pickup time must be in the future.")
    private LocalDateTime pickupTime;
}