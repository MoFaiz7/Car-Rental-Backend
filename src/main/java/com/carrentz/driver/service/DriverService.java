package com.carrentz.driver.service;

import com.carrentz.driver.dto.DriverRequest;
import com.carrentz.driver.dto.DriverResponse;
import org.springframework.data.domain.Page;         // --- MODIFIED: Import added
import org.springframework.data.domain.Pageable;    // --- MODIFIED: Import added

public interface DriverService {
    DriverResponse createDriver(DriverRequest driverRequest);
    DriverResponse getDriverById(Long id);

    // --- MODIFIED: To support pagination and search ---
    Page<DriverResponse> getAllDrivers(Pageable pageable, String searchTerm);

    DriverResponse updateDriver(Long id, DriverRequest driverRequest);
    void deleteDriver(Long id);
    DriverResponse updateServiceability(Long id, boolean isServiceable);
    DriverResponse updateAvailability(Long id, boolean isAvailable);
}