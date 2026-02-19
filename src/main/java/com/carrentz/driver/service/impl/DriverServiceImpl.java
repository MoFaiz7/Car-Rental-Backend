package com.carrentz.driver.service.impl;

import com.carrentz.driver.dto.DriverRequest;
import com.carrentz.driver.dto.DriverResponse;
import com.carrentz.driver.entity.Driver;
import com.carrentz.common.exception.DuplicateResourceException;
import com.carrentz.common.exception.ResourceNotFoundException;
import com.carrentz.driver.mapper.DriverMapper;
import com.carrentz.driver.repository.DriverRepository;
import com.carrentz.driver.service.DriverService;
import com.carrentz.driver.specification.DriverSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final DriverRepository driverRepository;
    private final DriverMapper driverMapper;
    private final DriverSpecification driverSpecification; // --- NEW: Inject specification

    @Override
    @Transactional
    public DriverResponse createDriver(DriverRequest driverRequest) {
        validateUniqueness(driverRequest.getLicenseNumber(), driverRequest.getContactNumber(), null);

        Driver driver = driverMapper.toEntity(driverRequest);

        if (driverRequest.getServiceable() == null) {
            driver.setServiceable(true);
        }
        if (driverRequest.getAvailable() == null) {
            driver.setAvailable(true);
        }

        Driver savedDriver = driverRepository.save(driver);
        return driverMapper.toResponse(savedDriver);
    }

    @Override
    @Transactional(readOnly = true)
    public DriverResponse getDriverById(Long id) {
        Driver driver = findServiceableDriverById(id);
        return driverMapper.toResponse(driver);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DriverResponse> getAllDrivers(Pageable pageable, String searchTerm) {
        // --- MODIFIED: Implementation for pagination and search ---
        Specification<Driver> spec = Specification
                .where(driverSpecification.isServiceable(true))
                .and(driverSpecification.searchByTerm(searchTerm));

        Page<Driver> driverPage = driverRepository.findAll(spec, pageable);
        return driverPage.map(driverMapper::toResponse);
    }

    @Override
    @Transactional
    public DriverResponse updateDriver(Long id, DriverRequest driverRequest) {
        Driver existingDriver = findServiceableDriverById(id);
        if (driverRequest.getLicenseNumber() != null || driverRequest.getContactNumber() != null) {
            validateUniqueness(driverRequest.getLicenseNumber(), driverRequest.getContactNumber(), id);
        }

        driverMapper.updateEntityFromRequest(driverRequest, existingDriver);
        Driver updatedDriver = driverRepository.save(existingDriver);
        return driverMapper.toResponse(updatedDriver);
    }

    @Override
    @Transactional
    public void deleteDriver(Long id) {
        Driver driver = findServiceableDriverById(id);
        driver.setServiceable(false);
        driver.setAvailable(false);
        driverRepository.save(driver);
    }

    @Override
    @Transactional
    public DriverResponse updateServiceability(Long id, boolean serviceable) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));

        driver.setServiceable(serviceable);
        if (!serviceable) {
            driver.setAvailable(false);
        }

        Driver updatedDriver = driverRepository.save(driver);
        return driverMapper.toResponse(updatedDriver);
    }

    @Override
    @Transactional
    public DriverResponse updateAvailability(Long id, boolean available) {
        Driver driver = findServiceableDriverById(id);
        driver.setAvailable(available);
        Driver updatedDriver = driverRepository.save(driver);
        return driverMapper.toResponse(updatedDriver);
    }

    private Driver findServiceableDriverById(Long id) {
        return driverRepository.findByIdAndServiceableTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));
    }

    private void validateUniqueness(String licenseNumber, String contactNumber, Long id) {
        if (id == null) {
            if (driverRepository.existsByLicenseNumber(licenseNumber)) {
                throw new DuplicateResourceException("Driver with license number '" + licenseNumber + "' already exists.");
            }
            if (driverRepository.existsByContactNumber(contactNumber)) {
                throw new DuplicateResourceException("Driver with contact number '" + contactNumber + "' already exists.");
            }
        } else {
            if (licenseNumber != null && driverRepository.existsByLicenseNumberAndIdNot(licenseNumber, id)) {
                throw new DuplicateResourceException("Another driver with license number '" + licenseNumber + "' already exists.");
            }
            if (contactNumber != null && driverRepository.existsByContactNumberAndIdNot(contactNumber, id)) {
                throw new DuplicateResourceException("Another driver with contact number '" + contactNumber + "' already exists.");
            }
        }
    }
}