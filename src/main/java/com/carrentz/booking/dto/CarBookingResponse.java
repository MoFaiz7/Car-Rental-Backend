package com.carrentz.booking.dto;

import com.carrentz.booking.enums.BookingStatus;
import com.carrentz.vehicle.dto.VehicleResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CarBookingResponse {
    private Long id;
    private BookingStatus status;
    private String bookingCategory;
    private String passengerName;
    private String passengerMobileNumber;
    private Double pickupLat;
    private Double pickupLng;
    private String pickupAddress;
    private Double dropLat;
    private Double dropLng;
    private String dropAddress;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
    private VehicleResponse vehicle;
    private Long userId;
    private Boolean isScheduled;
}