package com.carrentz.booking.repository;

import com.carrentz.booking.entity.DriverBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // --- MODIFIED: Import added
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// --- MODIFIED: Extended JpaSpecificationExecutor ---
public interface DriverBookingRepository
        extends JpaRepository<DriverBooking, Long>, JpaSpecificationExecutor<DriverBooking> {
    List<DriverBooking> findByUser_IdOrderByStartTimeDesc(Long userId);

    Optional<DriverBooking> findByUser_IdAndId(Long userId, Long bookingId);
}