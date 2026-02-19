package com.carrentz.pricing.client;

import com.carrentz.pricing.dto.MatrixResult;

/**
 * Interface defining the contract for calculating distance and duration
 * between two geographic coordinates.
 */
public interface DistanceService {

    /**
     * Calculates the estimated distance and travel duration between a source and a
     * destination point.
     *
     * @param sourceLat Latitude of the starting point.
     * @param sourceLng Longitude of the starting point.
     * @param destLat   Latitude of the destination point.
     * @param destLng   Longitude of the destination point.
     * @param profile   The routing profile (e.g., "driving", "walking", "cycling").
     * @return A {@link MatrixResult} containing the distance (meters) and duration
     *         (seconds).
     */
    MatrixResult getDistanceAndDuration(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile);
}
