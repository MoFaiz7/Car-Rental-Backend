package com.carrentz.booking.controller;

import com.carrentz.booking.dto.CarBookingRequest;
import com.carrentz.booking.dto.CarBookingResponse;
import com.carrentz.user.entity.User;
import com.carrentz.booking.service.CarBookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings/cars")
@RequiredArgsConstructor
public class CarBookingController {

    private final CarBookingService carBookingService;

    @PostMapping
    public ResponseEntity<CarBookingResponse> createCarBooking(
            @Valid @RequestBody CarBookingRequest request,
            Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return new ResponseEntity<>(carBookingService.createCarBooking(request, currentUser), HttpStatus.CREATED);
    }

    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<CarBookingResponse> cancelMyBooking(
            @PathVariable Long bookingId,
            Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(carBookingService.cancelBookingByUser(bookingId, currentUser));
    }
}