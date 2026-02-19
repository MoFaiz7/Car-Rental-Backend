package com.carrentz.vehicle.specification;

import com.carrentz.vehicle.entity.Vehicle;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class VehicleSpecification {

    /**
     * Creates a specification to search for vehicles based on a general search term.
     * The search is case-insensitive and checks against the vehicle's name, number plate, and type.
     *
     * @param term The search term. Can be null or empty, in which case no filtering is applied.
     * @return A {@link Specification} for the {@link Vehicle} entity.
     */
    public Specification<Vehicle> searchByTerm(String term) {
        return (root, query, criteriaBuilder) -> {
            if (term == null || term.trim().isEmpty()) {
                return criteriaBuilder.conjunction(); // Returns all results if search term is empty
            }

            String likePattern = "%" + term.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("numberPlate")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("vehicleType").as(String.class)), likePattern)
            );
        };
    }

    /**
     * Creates a specification to filter vehicles by their serviceable status.
     *
     * @param isServiceable The serviceable status to filter by.
     * @return A {@link Specification} for the {@link Vehicle} entity.
     */
    public Specification<Vehicle> isServiceable(boolean isServiceable) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("serviceable"), isServiceable);
    }
}