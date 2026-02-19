package com.carrentz.booking.dto;

import com.carrentz.booking.enums.BookingStatus;
import com.carrentz.driver.dto.DriverResponse;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DriverBookingResponse {
    private Long id;
    private BookingStatus status;
    private String bookingCategory;
    private String passengerName;
    private String passengerMobileNumber;
    private String pickupAddress;
    private String dropAddress;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
    private DriverResponse driver;
    private Long userId;
    private Boolean isScheduled;
}