package com.carrentz.booking.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Request to create a driver booking (hire with timeframe)")
public class DriverBookingRequest {

    @Schema(description = "Name of the passenger", example = "Priya Patel")
    @NotBlank(message = "Passenger name cannot be blank.")
    private String passengerName;

    @Schema(description = "Passenger's mobile number", example = "+919876543211")
    @NotBlank(message = "Passenger mobile number cannot be blank.")
    @Pattern(regexp = "^\\+?[0-9. ()-]{7,20}$", message = "Invalid mobile number format.")
    private String passengerMobileNumber;

    @Schema(description = "Booking category (e.g., full-day, half-day)", example = "full-day")
    @NotBlank(message = "Booking category cannot be blank.")
    private String bookingCategory;

    @Schema(description = "Pickup latitude (Mumbai Airport)", example = "19.0896")
    @NotNull(message = "Pickup latitude cannot be null")
    @Min(value = -90, message = "Latitude must be between -90 and 90")
    @Max(value = 90, message = "Latitude must be between -90 and 90")
    private Double pickupLat;

    @Schema(description = "Pickup longitude (Mumbai Airport)", example = "72.8656")
    @NotNull(message = "Pickup longitude cannot be null")
    @Min(value = -180, message = "Longitude must be between -180 and 180")
    @Max(value = 180, message = "Longitude must be between -180 and 180")
    private Double pickupLng;

    @Schema(description = "Human-readable pickup location", example = "Mumbai International Airport, T2")
    @NotBlank(message = "Pickup address cannot be blank")
    private String pickupAddress;

    @Schema(description = "Drop-off latitude (Pune)", example = "18.5204")
    @NotNull(message = "Drop latitude cannot be null")
    @Min(value = -90, message = "Latitude must be between -90 and 90")
    @Max(value = 90, message = "Latitude must be between -90 and 90")
    private Double dropLat;

    @Schema(description = "Drop-off longitude (Pune)", example = "73.8567")
    @NotNull(message = "Drop longitude cannot be null")
    @Min(value = -180, message = "Longitude must be between -180 and 180")
    @Max(value = 180, message = "Longitude must be between -180 and 180")
    private Double dropLng;

    @Schema(description = "Human-readable drop-off location", example = "Pune Railway Station, Pune")
    @NotBlank(message = "Drop address cannot be blank")
    private String dropAddress;

    @Schema(description = "Driver hire start time", example = "2026-03-01T09:00:00", type = "string", format = "date-time")
    @NotNull(message = "Start time cannot be null.")
    @Future(message = "Booking start time must be in the future.")
    private LocalDateTime startTime;

    @Schema(description = "Driver hire end time", example = "2026-03-01T18:00:00", type = "string", format = "date-time")
    @NotNull(message = "End time cannot be null.")
    @Future(message = "Booking end time must be in the future.")
    private LocalDateTime endTime;
}