package com.carrentz.pricing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object for requesting a price calculation.
 */
@Data
@Schema(description = "Request to calculate ride price between two points")
public class PriceCalculationRequest {

    @Schema(description = "Source latitude (Mumbai CST)", example = "18.9398")
    @NotNull(message = "Source latitude cannot be null")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double sourceLat;

    @Schema(description = "Source longitude (Mumbai CST)", example = "72.8355")
    @NotNull(message = "Source longitude cannot be null")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double sourceLng;

    @Schema(description = "Destination latitude (Bandra)", example = "19.0596")
    @NotNull(message = "Destination latitude cannot be null")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private Double destLat;

    @Schema(description = "Destination longitude (Bandra)", example = "72.8295")
    @NotNull(message = "Destination longitude cannot be null")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private Double destLng;

    @Schema(description = "Routing profile", example = "driving", allowableValues = { "driving", "walking", "cycling" })
    @NotBlank(message = "Routing profile cannot be blank (e.g., 'driving')")
    private String profile;

    @Schema(description = "Pricing strategy bean name", example = "distanceBasedPricing", allowableValues = {
            "distanceBasedPricing", "durationBasedPricing" })
    @NotBlank(message = "Strategy selector cannot be blank (e.g., 'distanceBasedPricing', 'durationBasedPricing')")
    private String strategySelector;

    @Schema(description = "Duration in seconds for time-based pricing (optional, for durationBasedPricing)", example = "3600")
    private Long requestedDurationSeconds;
}
