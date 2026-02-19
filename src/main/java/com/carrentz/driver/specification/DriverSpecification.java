package com.carrentz.driver.specification;

import com.carrentz.driver.entity.Driver;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class DriverSpecification {

    /**
     * Creates a specification to search for drivers based on a general search term.
     * The search is case-insensitive and checks against the driver's first name, last name,
     * license number, and contact number.
     *
     * @param term The search term. Can be null or empty, in which case no filtering is applied.
     * @return A {@link Specification} for the {@link Driver} entity.
     */
    public Specification<Driver> searchByTerm(String term) {
        return (root, query, criteriaBuilder) -> {
            if (term == null || term.trim().isEmpty()) {
                return criteriaBuilder.conjunction(); // Returns all results if search term is empty
            }

            String likePattern = "%" + term.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("licenseNumber")), likePattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("contactNumber")), likePattern)
            );
        };
    }

    /**
     * Creates a specification to filter drivers by their serviceable status.
     *
     * @param isServiceable The serviceable status to filter by.
     * @return A {@link Specification} for the {@link Driver} entity.
     */
    public Specification<Driver> isServiceable(boolean isServiceable) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("serviceable"), isServiceable);
    }
}