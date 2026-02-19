package com.carrentz.booking.service;

import com.carrentz.booking.dto.CarBookingRequest;
import com.carrentz.booking.dto.CarBookingResponse;
import com.carrentz.user.entity.User;
import org.springframework.data.domain.Page;         // --- MODIFIED: Import added
import org.springframework.data.domain.Pageable;    // --- MODIFIED: Import added

public interface CarBookingService {
    CarBookingResponse createCarBooking(CarBookingRequest request, User currentUser);
    CarBookingResponse approveBookingByAdmin(Long bookingId);
    CarBookingResponse cancelBookingByAdmin(Long bookingId);
    CarBookingResponse completeBookingByAdmin(Long bookingId);
    CarBookingResponse cancelBookingByUser(Long bookingId, User currentUser);

    // --- MODIFIED: Granular methods now support pagination and search ---
    Page<CarBookingResponse> getAllCarBookings(Pageable pageable, String searchTerm);
    Page<CarBookingResponse> getAllScheduledBookings(Pageable pageable, String searchTerm);
    Page<CarBookingResponse> getAllImmediateBookings(Pageable pageable, String searchTerm);
    Page<CarBookingResponse> getAllPendingScheduledBookings(Pageable pageable, String searchTerm);
    Page<CarBookingResponse> getAllPendingImmediateBookings(Pageable pageable, String searchTerm);
}