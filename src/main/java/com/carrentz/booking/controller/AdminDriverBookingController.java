package com.carrentz.booking.controller;

import com.carrentz.booking.dto.DriverBookingResponse;
import com.carrentz.booking.service.DriverBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/bookings/drivers")
@RequiredArgsConstructor
public class AdminDriverBookingController {

    private final DriverBookingService driverBookingService;

    // --- MODIFIED: All GET endpoints now accept pagination and search parameters ---
    // Example URL: /api/v1/admin/bookings/drivers?page=0&size=5&search=pending
    @GetMapping
    public ResponseEntity<Page<DriverBookingResponse>> getAllBookings(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(driverBookingService.getAllDriverBookings(pageable, search));
    }

    @GetMapping("/status/pending")
    public ResponseEntity<Page<DriverBookingResponse>> getAllPendingBookings(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(driverBookingService.getAllPendingDriverBookings(pageable, search));
    }

    // --- Other PUT endpoints remain unchanged ---
    @PutMapping("/{id}/approve")
    public ResponseEntity<DriverBookingResponse> approveBooking(@PathVariable Long id) {
        return ResponseEntity.ok(driverBookingService.approveBookingByAdmin(id));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<DriverBookingResponse> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(driverBookingService.cancelBookingByAdmin(id));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<DriverBookingResponse> completeBooking(@PathVariable Long id) {
        return ResponseEntity.ok(driverBookingService.completeBookingByAdmin(id));
    }
}