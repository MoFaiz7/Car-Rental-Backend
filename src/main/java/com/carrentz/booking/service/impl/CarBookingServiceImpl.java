package com.carrentz.booking.service.impl;

import com.carrentz.booking.dto.CarBookingRequest;
import com.carrentz.booking.dto.CarBookingResponse;
import com.carrentz.booking.entity.CarBooking;
import com.carrentz.user.entity.User;
import com.carrentz.vehicle.entity.Vehicle;
import com.carrentz.booking.enums.BookingStatus;
import com.carrentz.common.exception.BookingLogicException;
import com.carrentz.common.exception.NoResourceAvailableException;
import com.carrentz.common.exception.ResourceNotFoundException;
import com.carrentz.booking.mapper.CarBookingMapper;
import com.carrentz.booking.repository.CarBookingRepository;
import com.carrentz.vehicle.repository.VehicleRepository;
import com.carrentz.booking.service.CarBookingService;
import com.carrentz.booking.specification.CarBookingSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CarBookingServiceImpl implements CarBookingService {

    private final CarBookingRepository carBookingRepository;
    private final VehicleRepository vehicleRepository;
    private final CarBookingMapper carBookingMapper;
    private final CarBookingSpecification carBookingSpecification;
    // Inject Notification Service
    private final BookingNotificationService notificationService;

    private static final long DEFAULT_BOOKING_DURATION_HOURS = 3;

    @Override
    @Transactional
    public CarBookingResponse createCarBooking(CarBookingRequest request, User currentUser) {
        boolean isScheduled = request.getPickupTime() != null;
        LocalDateTime startTime = isScheduled ? request.getPickupTime() : LocalDateTime.now();
        LocalDateTime endTime = startTime.plusHours(DEFAULT_BOOKING_DURATION_HOURS);

        var availableVehicles = vehicleRepository.findAndLockFirstAvailableVehicleByType(
                request.getVehicleType(), PageRequest.of(0, 1));

        if (availableVehicles.isEmpty()) {
            throw new NoResourceAvailableException("No vehicles of type " + request.getVehicleType() + " are available.");
        }
        Vehicle assignedVehicle = availableVehicles.get(0);

        assignedVehicle.setAvailable(false);
        vehicleRepository.save(assignedVehicle);

        CarBooking booking = CarBooking.builder()
                .user(currentUser)
                .vehicle(assignedVehicle)
                .bookingCategory(request.getBookingCategory())
                .passengerName(request.getPassengerName())
                .passengerMobileNumber(request.getPassengerMobileNumber())
                .pickupLat(request.getPickupLat())
                .pickupLng(request.getPickupLng())
                .pickupAddress(request.getPickupAddress())
                .dropLat(request.getDropLat())
                .dropLng(request.getDropLng())
                .dropAddress(request.getDropAddress())
                .startTime(startTime)
                .endTime(endTime)
                .status(BookingStatus.PENDING)
                .isScheduled(isScheduled)
                .build();

        CarBooking savedBooking = carBookingRepository.save(booking);

        // 1. NOTIFICATION: Ride Booked
        notificationService.sendBookingConfirmation(savedBooking, currentUser);

        return carBookingMapper.toResponse(savedBooking);
    }

    @Override
    @Transactional
    public CarBookingResponse approveBookingByAdmin(Long bookingId) {
        CarBooking booking = findBookingById(bookingId);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BookingLogicException("Only PENDING bookings can be approved.");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        CarBooking savedBooking = carBookingRepository.save(booking);

        // 2. NOTIFICATION: Admin Confirmed
        notificationService.sendBookingApproval(savedBooking, savedBooking.getUser());

        return carBookingMapper.toResponse(savedBooking);
    }

    @Override
    @Transactional
    public CarBookingResponse cancelBookingByAdmin(Long bookingId) {
        CarBooking booking = findBookingById(bookingId);
        User user = booking.getUser();

        CarBookingResponse response = updateBookingStatusAndReleaseVehicle(bookingId, BookingStatus.CANCELLED);

        // 3. NOTIFICATION: Admin Cancelled
        notificationService.sendBookingCancellation(booking, user, "Cancelled by Admin");

        return response;
    }

    @Override
    @Transactional
    public CarBookingResponse completeBookingByAdmin(Long bookingId) {
        CarBooking booking = findBookingById(bookingId);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingLogicException("Only CONFIRMED bookings can be completed.");
        }

        CarBookingResponse response = updateBookingStatusAndReleaseVehicle(booking.getId(), BookingStatus.COMPLETED);

        // 4. NOTIFICATION: Ride Completed
        notificationService.sendRideCompletion(booking, booking.getUser());

        return response;
    }

    @Override
    @Transactional
    public CarBookingResponse cancelBookingByUser(Long bookingId, User currentUser) {
        CarBooking booking = carBookingRepository.findByUser_IdAndId(currentUser.getId(), bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId + " for the current user."));

        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingLogicException("Booking cannot be cancelled as it is already " + booking.getStatus());
        }

        CarBookingResponse response = updateBookingStatusAndReleaseVehicle(booking.getId(), BookingStatus.CANCELLED);

        // Notification for user cancellation (Optional, usually just an acknowledgement)
        notificationService.sendBookingCancellation(booking, currentUser, "Cancelled by User");

        return response;
    }

    // ... (Rest of existing methods: updateBookingStatusAndReleaseVehicle, findBookingById, and Read-Only methods) ...

    private CarBooking findBookingById(Long bookingId) {
        return carBookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Car booking not found with id: " + bookingId));
    }

    private CarBookingResponse updateBookingStatusAndReleaseVehicle(Long bookingId, BookingStatus newStatus) {
        CarBooking booking = findBookingById(bookingId);
        Vehicle vehicle = booking.getVehicle();

        if (vehicle != null) {
            vehicle.setAvailable(true);
            vehicleRepository.save(vehicle);
        }

        booking.setStatus(newStatus);
        return carBookingMapper.toResponse(carBookingRepository.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarBookingResponse> getAllCarBookings(Pageable pageable, String searchTerm) {
        Specification<CarBooking> spec = carBookingSpecification.searchByTerm(searchTerm);
        return carBookingRepository.findAll(spec, pageable).map(carBookingMapper::toResponse);
    }

    // ... Include other getters (getAllScheduledBookings, etc.) exactly as they were in your code

    @Override
    @Transactional(readOnly = true)
    public Page<CarBookingResponse> getAllScheduledBookings(Pageable pageable, String searchTerm) {
        Specification<CarBooking> spec = Specification
                .where(carBookingSpecification.isScheduled(true))
                .and(carBookingSpecification.searchByTerm(searchTerm));
        return carBookingRepository.findAll(spec, pageable).map(carBookingMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarBookingResponse> getAllImmediateBookings(Pageable pageable, String searchTerm) {
        Specification<CarBooking> spec = Specification
                .where(carBookingSpecification.isScheduled(false))
                .and(carBookingSpecification.searchByTerm(searchTerm));
        return carBookingRepository.findAll(spec, pageable).map(carBookingMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarBookingResponse> getAllPendingScheduledBookings(Pageable pageable, String searchTerm) {
        Specification<CarBooking> spec = Specification
                .where(carBookingSpecification.hasStatus(BookingStatus.PENDING))
                .and(carBookingSpecification.isScheduled(true))
                .and(carBookingSpecification.searchByTerm(searchTerm));
        return carBookingRepository.findAll(spec, pageable).map(carBookingMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarBookingResponse> getAllPendingImmediateBookings(Pageable pageable, String searchTerm) {
        Specification<CarBooking> spec = Specification
                .where(carBookingSpecification.hasStatus(BookingStatus.PENDING))
                .and(carBookingSpecification.isScheduled(false))
                .and(carBookingSpecification.searchByTerm(searchTerm));
        return carBookingRepository.findAll(spec, pageable).map(carBookingMapper::toResponse);
    }
}