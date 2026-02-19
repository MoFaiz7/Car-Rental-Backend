package com.carrentz.pricing.strategy.impl;

import com.carrentz.pricing.client.DistanceService;
import com.carrentz.pricing.dto.MatrixResult;
import com.carrentz.pricing.strategy.PriceCalculationStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pricing strategy implementation that calculates fare primarily based on
 * distance.
 * Includes a base fare, a per-kilometer charge, and a small per-minute charge.
 */
@Component("distanceBasedPricing")
public class DistanceBasedPriceCalculationStrategy implements PriceCalculationStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DistanceBasedPriceCalculationStrategy.class);

    private final DistanceService distanceService;

    // --- Pricing Parameters (Consider making these configurable) ---
    private static final BigDecimal BASE_FARE = new BigDecimal("50.00"); // e.g., 50 INR
    private static final BigDecimal PER_KILOMETER_RATE = new BigDecimal("12.00"); // e.g., 12 INR per km
    private static final BigDecimal PER_MINUTE_RATE = new BigDecimal("1.00"); // e.g., 1 INR per minute

    @Autowired
    public DistanceBasedPriceCalculationStrategy(DistanceService distanceService) {
        this.distanceService = distanceService;
    }

    /**
     * {@inheritDoc}
     * Calculates price = BASE_FARE + (distanceInKm * PER_KILOMETER_RATE) +
     * (durationInMinutes * PER_MINUTE_RATE).
     */
    @Override
    public BigDecimal calculatePriceForSrcDest(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile) {
        try {
            MatrixResult matrixResult = distanceService.getDistanceAndDuration(sourceLat, sourceLng, destLat, destLng,
                    profile);

            double distanceInMeters = matrixResult.getDistance();
            double durationInSeconds = matrixResult.getDuration();

            // Convert to KM and Minutes
            BigDecimal distanceInKm = BigDecimal.valueOf(distanceInMeters / 1000.0);
            BigDecimal durationInMinutes = BigDecimal.valueOf(durationInSeconds / 60.0);

            // Calculate components
            BigDecimal distanceCharge = distanceInKm.multiply(PER_KILOMETER_RATE);
            BigDecimal durationCharge = durationInMinutes.multiply(PER_MINUTE_RATE);

            // Calculate total price
            BigDecimal totalPrice = BASE_FARE.add(distanceCharge).add(durationCharge);

            // Scale to 2 decimal places (common for currency)
            BigDecimal finalPrice = totalPrice.setScale(2, RoundingMode.HALF_UP);
            logger.info("Calculated Distance-Based Price: Base={}, DistanceCharge={}, DurationCharge={}, Total={}",
                    BASE_FARE, distanceCharge, durationCharge, finalPrice);

            return finalPrice;

        } catch (Exception e) {
            logger.error("Error calculating distance-based price: {}", e.getMessage(), e);
            throw new RuntimeException("Could not calculate price due to an error fetching route data.", e);
        }
    }

    /**
     * {@inheritDoc}
     * This strategy focuses on distance, so this method delegates to the src-dest
     * calculation.
     * For dedicated duration-based pricing (like driver hire), use
     * DurationBasedPriceCalculationStrategy.
     */
    @Override
    public BigDecimal calculatePriceForTimeDuration(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile,
            long requestedDurationSeconds) {
        logger.warn("Using DistanceBasedPriceCalculationStrategy for a time duration calculation. " +
                "Consider using DurationBasedPriceCalculationStrategy for dedicated time-based pricing.");
        return calculatePriceForSrcDest(sourceLat, sourceLng, destLat, destLng, profile);
    }
}
