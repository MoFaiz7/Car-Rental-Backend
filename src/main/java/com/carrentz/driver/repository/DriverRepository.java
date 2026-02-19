package com.carrentz.driver.repository;

import com.carrentz.driver.entity.Driver;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // --- MODIFIED: Import added
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// --- MODIFIED: Extended JpaSpecificationExecutor ---
public interface DriverRepository extends JpaRepository<Driver, Long>, JpaSpecificationExecutor<Driver> {

    Optional<Driver> findByIdAndServiceableTrue(Long id);

    List<Driver> findAllByServiceableTrue();

    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByContactNumber(String contactNumber);
    boolean existsByLicenseNumberAndIdNot(String licenseNumber, Long id);
    boolean existsByContactNumberAndIdNot(String contactNumber, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Driver d WHERE d.available = true AND d.serviceable = true")
    List<Driver> findAndLockFirstAvailableDriver(Pageable pageable);
}