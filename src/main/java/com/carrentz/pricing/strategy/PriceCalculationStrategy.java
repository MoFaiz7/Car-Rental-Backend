package com.carrentz.pricing.strategy;

import java.math.BigDecimal;

/**
 * Interface defining different strategies for calculating ride prices.
 * Implementations will use various factors like distance, duration, vehicle
 * type etc.
 */
public interface PriceCalculationStrategy {

    /**
     * Calculates the price for a ride primarily based on the estimated distance
     * between source and destination. It may also factor in the estimated duration.
     * This is typical for standard point-to-point car bookings.
     *
     * @param sourceLat Latitude of the starting point.
     * @param sourceLng Longitude of the starting point.
     * @param destLat   Latitude of the destination point.
     * @param destLng   Longitude of the destination point.
     * @param profile   The routing profile (e.g., "driving") to use for
     *                  estimations.
     * @return The calculated price as a BigDecimal.
     */
    BigDecimal calculatePriceForSrcDest(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile);

    /**
     * Calculates the price for a ride primarily based on a specified time duration.
     * The core calculation is often based on the requested booking duration (e.g.,
     * driver hire).
     *
     * @param sourceLat                Latitude of the starting point (may be used
     *                                 for base fare calculation).
     * @param sourceLng                Longitude of the starting point.
     * @param destLat                  Latitude of the destination point (may be
     *                                 used for zone pricing).
     * @param destLng                  Longitude of the destination point.
     * @param profile                  The routing profile (e.g., "driving").
     * @param requestedDurationSeconds The duration requested by the user, in
     *                                 seconds (e.g., for driver hire).
     * @return The calculated price as a BigDecimal.
     */
    BigDecimal calculatePriceForTimeDuration(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile,
            long requestedDurationSeconds);
}
