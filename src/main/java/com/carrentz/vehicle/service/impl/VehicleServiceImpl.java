package com.carrentz.vehicle.service.impl;

import com.carrentz.vehicle.dto.VehicleRequest;
import com.carrentz.vehicle.dto.VehicleResponse;
import com.carrentz.vehicle.entity.Vehicle;
import com.carrentz.common.exception.ResourceNotFoundException;
import com.carrentz.vehicle.mapper.VehicleMapper;
import com.carrentz.vehicle.repository.VehicleRepository;
import com.carrentz.vehicle.service.VehicleService;
import com.carrentz.vehicle.specification.VehicleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final VehicleSpecification vehicleSpecification; // --- NEW: Inject specification

    @Override
    @Transactional
    public VehicleResponse createVehicle(VehicleRequest vehicleRequest) {
        if (vehicleRepository.existsByNumberPlate(vehicleRequest.getNumberPlate())) {
            throw new DataIntegrityViolationException("Vehicle with number plate '" + vehicleRequest.getNumberPlate() + "' already exists.");
        }
        Vehicle vehicle = vehicleMapper.toEntity(vehicleRequest);

        if (vehicleRequest.getServiceable() == null) {
            vehicle.setServiceable(true);
        }
        if (vehicleRequest.getAvailable() == null) {
            vehicle.setAvailable(true);
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(savedVehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findByIdAndServiceableTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        return vehicleMapper.toResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponse> getAllVehicles(Pageable pageable, String searchTerm) {
        // --- MODIFIED: Implementation for pagination and search ---
        Specification<Vehicle> spec = Specification
                .where(vehicleSpecification.isServiceable(true))
                .and(vehicleSpecification.searchByTerm(searchTerm));

        Page<Vehicle> vehiclePage = vehicleRepository.findAll(spec, pageable);
        return vehiclePage.map(vehicleMapper::toResponse);
    }

    @Override
    @Transactional
    public VehicleResponse updateVehicle(Long id, VehicleRequest vehicleRequest) {
        Vehicle existingVehicle = vehicleRepository.findByIdAndServiceableTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        if (vehicleRequest.getNumberPlate() != null && vehicleRepository.existsByNumberPlateAndIdNot(vehicleRequest.getNumberPlate(), id)) {
            throw new DataIntegrityViolationException("Another vehicle with number plate '" + vehicleRequest.getNumberPlate() + "' already exists.");
        }

        vehicleMapper.updateEntityFromRequest(vehicleRequest, existingVehicle);
        Vehicle updatedVehicle = vehicleRepository.save(existingVehicle);
        return vehicleMapper.toResponse(updatedVehicle);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findByIdAndServiceableTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        vehicle.setServiceable(false);
        vehicle.setAvailable(false);
        vehicleRepository.save(vehicle);
    }

    @Override
    @Transactional
    public VehicleResponse updateServiceability(Long id, boolean serviceable) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        vehicle.setServiceable(serviceable);
        if (!serviceable) {
            vehicle.setAvailable(false);
        }

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(updatedVehicle);
    }

    @Override
    @Transactional
    public VehicleResponse updateAvailability(Long id, boolean available) {
        Vehicle vehicle = vehicleRepository.findByIdAndServiceableTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cannot update availability for a non-serviceable vehicle with id: " + id));

        vehicle.setAvailable(available);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(updatedVehicle);
    }
}