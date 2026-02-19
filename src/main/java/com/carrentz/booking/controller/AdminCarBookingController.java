package com.carrentz.booking.controller;

import com.carrentz.booking.dto.CarBookingResponse;
import com.carrentz.booking.service.CarBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/bookings/cars")
@RequiredArgsConstructor
public class AdminCarBookingController {

    private final CarBookingService carBookingService;

    // --- MODIFIED: All GET endpoints now accept pagination and search parameters ---
    // Example URL: /api/v1/admin/bookings/cars?page=0&size=5&search=john
    @GetMapping
    public ResponseEntity<Page<CarBookingResponse>> getAllBookings(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(carBookingService.getAllCarBookings(pageable, search));
    }

    @GetMapping("/scheduled")
    public ResponseEntity<Page<CarBookingResponse>> getAllScheduledBookings(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(carBookingService.getAllScheduledBookings(pageable, search));
    }

    @GetMapping("/immediate")
    public ResponseEntity<Page<CarBookingResponse>> getAllImmediateBookings(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(carBookingService.getAllImmediateBookings(pageable, search));
    }

    @GetMapping("/scheduled/status/pending")
    public ResponseEntity<Page<CarBookingResponse>> getAllPendingScheduledBookings(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(carBookingService.getAllPendingScheduledBookings(pageable, search));
    }

    @GetMapping("/immediate/status/pending")
    public ResponseEntity<Page<CarBookingResponse>> getAllPendingImmediateBookings(
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(carBookingService.getAllPendingImmediateBookings(pageable, search));
    }

    // --- Other PUT endpoints remain unchanged ---
    @PutMapping("/{id}/approve")
    public ResponseEntity<CarBookingResponse> approveBooking(@PathVariable Long id) {
        return ResponseEntity.ok(carBookingService.approveBookingByAdmin(id));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<CarBookingResponse> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(carBookingService.cancelBookingByAdmin(id));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<CarBookingResponse> completeBooking(@PathVariable Long id) {
        return ResponseEntity.ok(carBookingService.completeBookingByAdmin(id));
    }
}