package com.carrentz.pricing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object containing the result of a price calculation.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriceCalculationResponse {

    /**
     * The estimated price calculated based on the requested strategy and parameters.
     */
    private BigDecimal estimatedPrice;

    /**
     * The strategy that was used for the calculation (e.g., "distanceBasedPricing").
     */
    private String strategyUsed;
}
