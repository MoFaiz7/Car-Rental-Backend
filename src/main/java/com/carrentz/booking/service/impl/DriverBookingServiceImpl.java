package com.carrentz.booking.service.impl;

import com.carrentz.booking.dto.DriverBookingRequest;
import com.carrentz.booking.dto.DriverBookingResponse;
import com.carrentz.driver.entity.Driver;
import com.carrentz.booking.entity.DriverBooking;
import com.carrentz.user.entity.User;
import com.carrentz.booking.enums.BookingStatus;
import com.carrentz.common.exception.BookingLogicException;
import com.carrentz.common.exception.NoResourceAvailableException;
import com.carrentz.common.exception.ResourceNotFoundException;
import com.carrentz.booking.mapper.DriverBookingMapper;
import com.carrentz.booking.repository.DriverBookingRepository;
import com.carrentz.driver.repository.DriverRepository;
import com.carrentz.booking.service.DriverBookingService;
import com.carrentz.booking.specification.DriverBookingSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverBookingServiceImpl implements DriverBookingService {

    private final DriverBookingRepository driverBookingRepository;
    private final DriverRepository driverRepository;
    private final DriverBookingMapper driverBookingMapper;
    private final DriverBookingSpecification driverBookingSpecification;
    // Inject Notification Service
    private final BookingNotificationService notificationService;

    @Override
    @Transactional
    public DriverBookingResponse createDriverBooking(DriverBookingRequest request, User currentUser) {
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new IllegalArgumentException("Booking end time cannot be before start time.");
        }

        List<Driver> availableDrivers = driverRepository.findAndLockFirstAvailableDriver(PageRequest.of(0, 1));

        if (availableDrivers.isEmpty()) {
            throw new NoResourceAvailableException("No drivers are available for the selected time period.");
        }
        Driver assignedDriver = availableDrivers.get(0);

        assignedDriver.setAvailable(false);
        driverRepository.save(assignedDriver);

        DriverBooking booking = DriverBooking.builder()
                .user(currentUser)
                .driver(assignedDriver)
                .bookingCategory(request.getBookingCategory())
                .passengerName(request.getPassengerName())
                .passengerMobileNumber(request.getPassengerMobileNumber())
                .pickupLat(request.getPickupLat())
                .pickupLng(request.getPickupLng())
                .pickupAddress(request.getPickupAddress())
                .dropLat(request.getDropLat())
                .dropLng(request.getDropLng())
                .dropAddress(request.getDropAddress())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(BookingStatus.PENDING)
                .isScheduled(true)
                .build();

        DriverBooking savedBooking = driverBookingRepository.save(booking);

        // 5. NOTIFICATION: User Hires Driver (Request)
        notificationService.sendDriverBookingCreated(savedBooking, currentUser);

        return driverBookingMapper.toResponse(savedBooking);
    }

    @Override
    @Transactional
    public DriverBookingResponse approveBookingByAdmin(Long bookingId) {
        DriverBooking booking = findBookingById(bookingId);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BookingLogicException("Only PENDING bookings can be approved.");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        DriverBooking savedBooking = driverBookingRepository.save(booking);

        // 6. NOTIFICATION: Admin Confirms Driver
        notificationService.sendDriverBookingApproval(savedBooking, savedBooking.getUser());

        return driverBookingMapper.toResponse(savedBooking);
    }

    @Override
    @Transactional
    public DriverBookingResponse cancelBookingByAdmin(Long bookingId) {
        return updateBookingStatusAndReleaseDriver(bookingId, BookingStatus.CANCELLED);
    }

    @Override
    @Transactional
    public DriverBookingResponse completeBookingByAdmin(Long bookingId) {
        DriverBooking booking = findBookingById(bookingId);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingLogicException("Only CONFIRMED bookings can be completed.");
        }
        return updateBookingStatusAndReleaseDriver(booking.getId(), BookingStatus.COMPLETED);
    }

    @Override
    @Transactional
    public DriverBookingResponse cancelBookingByUser(Long bookingId, User currentUser) {
        DriverBooking booking = driverBookingRepository.findByUser_IdAndId(currentUser.getId(), bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with id: " + bookingId + " for the current user."));

        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingLogicException("Booking cannot be cancelled as it is already " + booking.getStatus());
        }
        return updateBookingStatusAndReleaseDriver(booking.getId(), BookingStatus.CANCELLED);
    }

    // --- Pagination and Search ---

    @Override
    @Transactional(readOnly = true)
    public Page<DriverBookingResponse> getAllDriverBookings(Pageable pageable, String searchTerm) {
        Specification<DriverBooking> spec = driverBookingSpecification.searchByTerm(searchTerm);
        return driverBookingRepository.findAll(spec, pageable).map(driverBookingMapper::toResponse);
    }

    @Override
    public Page<DriverBookingResponse> getAllPendingDriverBookings(Pageable pageable, String searchTerm) {
        Specification<DriverBooking> spec = Specification
                .where(driverBookingSpecification.hasStatus(BookingStatus.PENDING))
                .and(driverBookingSpecification.searchByTerm(searchTerm));
        return driverBookingRepository.findAll(spec, pageable).map(driverBookingMapper::toResponse);
    }

    private DriverBooking findBookingById(Long bookingId) {
        return driverBookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver booking not found with id: " + bookingId));
    }

    private DriverBookingResponse updateBookingStatusAndReleaseDriver(Long bookingId, BookingStatus newStatus) {
        DriverBooking booking = findBookingById(bookingId);
        Driver driver = booking.getDriver();

        if (driver != null) {
            driver.setAvailable(true);
            driverRepository.save(driver);
        }

        booking.setStatus(newStatus);
        return driverBookingMapper.toResponse(driverBookingRepository.save(booking));
    }
}