package com.carrentz.vehicle.repository;

import com.carrentz.vehicle.entity.Vehicle;
import com.carrentz.vehicle.enums.VehicleTypeEnums;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // --- MODIFIED: Import added
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// --- MODIFIED: Extended JpaSpecificationExecutor ---
public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    Optional<Vehicle> findByIdAndServiceableTrue(Long id);

    List<Vehicle> findAllByServiceableTrue();

    boolean existsByNumberPlate(String numberPlate);

    boolean existsByNumberPlateAndIdNot(String numberPlate, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicle v WHERE v.available = true AND v.serviceable = true AND v.vehicleType = :vehicleType")
    List<Vehicle> findAndLockFirstAvailableVehicleByType(@Param("vehicleType") VehicleTypeEnums vehicleType, Pageable pageable);
}