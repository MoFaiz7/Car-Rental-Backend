package com.carrentz.vehicle.service;

import com.carrentz.vehicle.dto.VehicleRequest;
import com.carrentz.vehicle.dto.VehicleResponse;
import org.springframework.data.domain.Page;         // --- MODIFIED: Import added
import org.springframework.data.domain.Pageable;    // --- MODIFIED: Import added

import java.util.List;

public interface VehicleService {
    VehicleResponse createVehicle(VehicleRequest vehicleRequest);
    VehicleResponse getVehicleById(Long id);

    // --- MODIFIED: To support pagination and search ---
    Page<VehicleResponse> getAllVehicles(Pageable pageable, String searchTerm);

    VehicleResponse updateVehicle(Long id, VehicleRequest vehicleRequest);
    void deleteVehicle(Long id);
    VehicleResponse updateServiceability(Long id, boolean isServiceable);
    VehicleResponse updateAvailability(Long id, boolean isAvailable);
}