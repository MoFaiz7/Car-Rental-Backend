package com.carrentz.pricing.service;

import com.carrentz.pricing.client.DistanceService;
import com.carrentz.pricing.dto.MatrixResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Built-in implementation of {@link DistanceService} using the Haversine
 * formula
 * for distance calculation and average speed estimation for duration.
 * No external API calls are made — all calculations are performed locally.
 *
 * <p>
 * The Haversine formula calculates the great-circle distance between two points
 * on a sphere given their latitude and longitude. A road factor multiplier is
 * applied
 * to approximate actual driving distance (roads are never straight lines).
 * </p>
 *
 * <p>
 * Duration is estimated by dividing the road-adjusted distance by a
 * configurable
 * average speed for the given profile (driving, walking, cycling).
 * </p>
 */
@Service
public class GeoCalculationService implements DistanceService {

    private static final Logger logger = LoggerFactory.getLogger(GeoCalculationService.class);

    private static final double EARTH_RADIUS_METERS = 6_371_000.0; // Earth's mean radius in meters

    /**
     * Road factor accounts for the fact that roads are not straight lines.
     * Typical values: 1.2 (highways) to 1.4 (city roads). Default: 1.3
     */
    @Value("${pricing.road-factor:1.3}")
    private double roadFactor;

    /**
     * Average driving speed in km/h. Used to estimate travel duration.
     * Default: 40 km/h (typical city driving).
     */
    @Value("${pricing.average-speed-kmh:40}")
    private double averageSpeedKmh;

    @Override
    public MatrixResult getDistanceAndDuration(double sourceLat, double sourceLng,
            double destLat, double destLng,
            String profile) {
        // Calculate straight-line distance using Haversine
        double haversineDistanceMeters = haversine(sourceLat, sourceLng, destLat, destLng);

        // Apply road factor to get approximate road distance
        double roadDistanceMeters = haversineDistanceMeters * roadFactor;

        // Get average speed for the profile
        double speedKmh = getSpeedForProfile(profile);

        // Duration = distance / speed (convert to consistent units)
        double roadDistanceKm = roadDistanceMeters / 1000.0;
        double durationHours = roadDistanceKm / speedKmh;
        double durationSeconds = durationHours * 3600.0;

        logger.info("Geo calculation: haversine={}m, roadDistance={}m, duration={}s (profile={}, speed={}km/h)",
                String.format("%.1f", haversineDistanceMeters),
                String.format("%.1f", roadDistanceMeters),
                String.format("%.1f", durationSeconds),
                profile,
                speedKmh);

        return new MatrixResult(roadDistanceMeters, durationSeconds);
    }

    /**
     * Calculates the great-circle distance between two points using the Haversine
     * formula.
     *
     * @param lat1 Latitude of point 1 (degrees)
     * @param lng1 Longitude of point 1 (degrees)
     * @param lat2 Latitude of point 2 (degrees)
     * @param lng2 Longitude of point 2 (degrees)
     * @return Distance in meters
     */
    private double haversine(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }

    /**
     * Returns a reasonable average speed in km/h for the given routing profile.
     */
    private double getSpeedForProfile(String profile) {
        if (profile == null) {
            return averageSpeedKmh;
        }
        return switch (profile.toLowerCase()) {
            case "walking" -> 5.0;
            case "cycling" -> 15.0;
            case "driving" -> averageSpeedKmh;
            default -> averageSpeedKmh;
        };
    }
}
