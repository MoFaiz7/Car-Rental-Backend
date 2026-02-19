package com.carrentz.booking.specification;

import com.carrentz.booking.entity.CarBooking;
import com.carrentz.booking.enums.BookingStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class CarBookingSpecification {

    /**
     * Creates a specification to search for bookings based on a general term.
     * The search is case-insensitive and checks against passenger details, addresses, booking ID,
     * and associated vehicle details (name and number plate).
     *
     * @param term The search term. Can be null or empty.
     * @return A {@link Specification} for the {@link CarBooking} entity.
     */
    public Specification<CarBooking> searchByTerm(String term) {
        return (root, query, criteriaBuilder) -> {
            if (term == null || term.trim().isEmpty()) {
                return criteriaBuilder.conjunction(); // No filter if term is empty
            }

            String likePattern = "%" + term.toLowerCase() + "%";

            // Join with Vehicle entity to search its fields
            query.distinct(true); // Avoid duplicates when joining
            var vehicleJoin = root.join("vehicle");

            return criteriaBuilder.or(
                    // Search on CarBooking fields
                    criteriaBuilder.like(root.get("id").as(String.class), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("passengerName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("passengerMobileNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("pickupAddress")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("dropAddress")), likePattern),
                    criteriaBuilder.like(root.get("status").as(String.class), likePattern),

                    // Search on joined Vehicle fields
                    criteriaBuilder.like(criteriaBuilder.lower(vehicleJoin.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(vehicleJoin.get("numberPlate")), likePattern)
            );
        };
    }

    /**
     * Creates a specification to filter bookings by their scheduled status.
     *
     * @param isScheduled The scheduled status to filter by.
     * @return A {@link Specification} for the {@link CarBooking} entity.
     */
    public Specification<CarBooking> isScheduled(boolean isScheduled) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("isScheduled"), isScheduled);
    }

    /**
     * Creates a specification to filter bookings by their status (e.g., PENDING).
     *
     * @param status The {@link BookingStatus} to filter by.
     * @return A {@link Specification} for the {@link CarBooking} entity.
     */
    public Specification<CarBooking> hasStatus(BookingStatus status) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), status);
    }
}