package com.carrentz.pricing.dto;

/**
 * A simple DTO to hold the extracted distance (in meters) and duration (in
 * seconds)
 * for a specific source-destination pair, calculated via the Haversine formula
 * with road-factor adjustment.
 */
public class MatrixResult {
    private final double distance; // in meters
    private final double duration; // in seconds

    /**
     * Constructs a MatrixResult.
     * 
     * @param distance Distance in meters.
     * @param duration Duration in seconds.
     */
    public MatrixResult(double distance, double duration) {
        this.distance = distance;
        this.duration = duration;
    }

    /**
     * Gets the distance in meters.
     * 
     * @return Distance in meters.
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Gets the duration in seconds.
     * 
     * @return Duration in seconds.
     */
    public double getDuration() {
        return duration;
    }
}
