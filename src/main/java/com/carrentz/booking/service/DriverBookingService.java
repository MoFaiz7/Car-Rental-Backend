package com.carrentz.booking.service;

import com.carrentz.booking.dto.DriverBookingRequest;
import com.carrentz.booking.dto.DriverBookingResponse;
import com.carrentz.user.entity.User;
import org.springframework.data.domain.Page;         // --- MODIFIED: Import added
import org.springframework.data.domain.Pageable;    // --- MODIFIED: Import added

public interface DriverBookingService {
    DriverBookingResponse createDriverBooking(DriverBookingRequest request, User currentUser);
    DriverBookingResponse approveBookingByAdmin(Long bookingId);
    DriverBookingResponse cancelBookingByAdmin(Long bookingId);
    DriverBookingResponse completeBookingByAdmin(Long bookingId);
    DriverBookingResponse cancelBookingByUser(Long bookingId, User currentUser);

    // --- MODIFIED: Methods now support pagination and search ---
    Page<DriverBookingResponse> getAllDriverBookings(Pageable pageable, String searchTerm);
    Page<DriverBookingResponse> getAllPendingDriverBookings(Pageable pageable, String searchTerm);
}