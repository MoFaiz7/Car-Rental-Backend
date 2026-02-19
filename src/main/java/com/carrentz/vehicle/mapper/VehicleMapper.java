package com.carrentz.vehicle.mapper;

import com.carrentz.vehicle.dto.VehicleRequest;
import com.carrentz.vehicle.dto.VehicleResponse;
import com.carrentz.vehicle.entity.Vehicle;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    VehicleMapper INSTANCE = Mappers.getMapper(VehicleMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Vehicle toEntity(VehicleRequest vehicleRequest);

    // --- CORRECTED ---
    // The incorrect @Mapping was removed from this method.
    // MapStruct will now correctly map entity.isAvailable to response.isAvailable by default.
    VehicleResponse toResponse(Vehicle vehicle);

    List<VehicleResponse> toResponseList(List<Vehicle> vehicles);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(VehicleRequest vehicleRequest, @MappingTarget Vehicle vehicle);
}