package com.carrentz.booking.repository;

import com.carrentz.booking.entity.CarBooking;
import com.carrentz.booking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // --- MODIFIED: Import added
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// --- MODIFIED: Extended JpaSpecificationExecutor ---
public interface CarBookingRepository extends JpaRepository<CarBooking, Long>, JpaSpecificationExecutor<CarBooking> {
    List<CarBooking> findByUser_IdOrderByStartTimeDesc(Long userId);
    Optional<CarBooking> findByUser_IdAndId(Long userId, Long bookingId);

    // --- NOTE: These methods are no longer needed as Specifications provide more flexibility ---
    // List<CarBooking> findByIsScheduled(boolean isScheduled);
    // List<CarBooking> findByStatusAndIsScheduled(BookingStatus status, boolean isScheduled);
}