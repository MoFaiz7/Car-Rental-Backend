package com.carrentz.pricing.strategy.impl;

import com.carrentz.pricing.client.DistanceService;
import com.carrentz.pricing.strategy.PriceCalculationStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pricing strategy implementation that calculates fare primarily based on
 * booking duration.
 * Often used for driver hires where the time is the main factor.
 */
@Component("durationBasedPricing")
public class DurationBasedPriceCalculationStrategy implements PriceCalculationStrategy {

    private static final Logger logger = LoggerFactory.getLogger(DurationBasedPriceCalculationStrategy.class);

    private final DistanceService distanceService;

    // --- Pricing Parameters (Make configurable) ---
    private static final BigDecimal BASE_FARE = new BigDecimal("100.00"); // Higher base for driver hire
    private static final BigDecimal PER_HOUR_RATE = new BigDecimal("150.00"); // e.g., 150 INR per hour

    @Autowired
    public DurationBasedPriceCalculationStrategy(DistanceService distanceService) {
        this.distanceService = distanceService;
    }

    /**
     * {@inheritDoc}
     * Uses estimated route duration to calculate an hourly-rate price.
     */
    @Override
    public BigDecimal calculatePriceForSrcDest(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile) {
        logger.warn("Using DurationBasedPriceCalculationStrategy for a source-destination calculation. " +
                "Result will be based on estimated route duration, not primarily distance.");
        try {
            long estimatedSeconds = (long) distanceService
                    .getDistanceAndDuration(sourceLat, sourceLng, destLat, destLng, profile).getDuration();
            return calculatePrice(estimatedSeconds);
        } catch (Exception e) {
            logger.error("Error calculating duration-based price from src/dest: {}", e.getMessage(), e);
            throw new RuntimeException("Could not calculate price due to an error fetching route data.", e);
        }
    }

    /**
     * {@inheritDoc}
     * Calculates price = BASE_FARE + (requestedDurationInHours * PER_HOUR_RATE).
     */
    @Override
    public BigDecimal calculatePriceForTimeDuration(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile,
            long requestedDurationSeconds) {
        logger.info("Calculating price based on requested duration: {} seconds", requestedDurationSeconds);
        return calculatePrice(requestedDurationSeconds);
    }

    /**
     * Helper method to calculate price based purely on duration in seconds.
     * 
     * @param durationSeconds Total duration in seconds.
     * @return Calculated price.
     */
    private BigDecimal calculatePrice(long durationSeconds) {
        if (durationSeconds <= 0) {
            return BASE_FARE.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal durationInHours = BigDecimal.valueOf(durationSeconds / 3600.0);
        BigDecimal durationCharge = durationInHours.multiply(PER_HOUR_RATE);
        BigDecimal totalPrice = BASE_FARE.add(durationCharge);
        BigDecimal finalPrice = totalPrice.setScale(2, RoundingMode.HALF_UP);
        logger.info("Calculated Duration-Based Price: Base={}, DurationCharge={}, Total={}",
                BASE_FARE, durationCharge, finalPrice);
        return finalPrice;
    }
}
