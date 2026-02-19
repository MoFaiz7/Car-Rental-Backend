package com.carrentz.booking.specification;

import com.carrentz.booking.entity.DriverBooking;
import com.carrentz.booking.enums.BookingStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class DriverBookingSpecification {

    /**
     * Creates a specification to search for driver bookings based on a general
     * term.
     * The search is case-insensitive and checks against passenger details,
     * addresses, booking ID,
     * booking status, and associated driver details (name, license number).
     *
     * @param term The search term. Can be null or empty.
     * @return A {@link Specification} for the {@link DriverBooking} entity.
     */
    public Specification<DriverBooking> searchByTerm(String term) {
        return (root, query, criteriaBuilder) -> {
            if (term == null || term.trim().isEmpty()) {
                return criteriaBuilder.conjunction(); // No filter if term is empty
            }

            String likePattern = "%" + term.toLowerCase() + "%";

            // Join with Driver entity to search its fields
            query.distinct(true); // Avoid duplicates when joining
            var driverJoin = root.join("driver");

            return criteriaBuilder.or(
                    // Search on DriverBooking fields
                    criteriaBuilder.like(root.get("id").as(String.class), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("passengerName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("passengerMobileNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("pickupAddress")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("dropAddress")), likePattern),
                    criteriaBuilder.like(root.get("status").as(String.class), likePattern),

                    // Search on joined Driver fields
                    criteriaBuilder.like(criteriaBuilder.lower(driverJoin.get("firstName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(driverJoin.get("lastName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(driverJoin.get("licenseNumber")), likePattern));
        };
    }

    /**
     * Creates a specification to filter bookings by their status (e.g., PENDING).
     *
     * @param status The {@link BookingStatus} to filter by.
     * @return A {@link Specification} for the {@link DriverBooking} entity.
     */
    public Specification<DriverBooking> hasStatus(BookingStatus status) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), status);
    }
}