package com.carrentz.booking.controller;

import com.carrentz.booking.dto.DriverBookingRequest;
import com.carrentz.booking.dto.DriverBookingResponse;
import com.carrentz.user.entity.User;
import com.carrentz.booking.service.DriverBookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings/drivers")
@RequiredArgsConstructor
public class DriverBookingController {

    private final DriverBookingService driverBookingService;

    @PostMapping
    public ResponseEntity<DriverBookingResponse> createDriverBooking(
            @Valid @RequestBody DriverBookingRequest request,
            Authentication authentication
    ) {
        User currentUser = (User) authentication.getPrincipal();
        DriverBookingResponse response = driverBookingService.createDriverBooking(request, currentUser);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<DriverBookingResponse> cancelMyBooking(
            @PathVariable Long bookingId,
            Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(driverBookingService.cancelBookingByUser(bookingId, currentUser));
    }
}