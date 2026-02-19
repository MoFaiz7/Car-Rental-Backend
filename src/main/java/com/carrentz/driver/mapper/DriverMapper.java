package com.carrentz.driver.mapper;

import com.carrentz.driver.dto.DriverRequest;
import com.carrentz.driver.dto.DriverResponse;
import com.carrentz.driver.entity.Driver;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DriverMapper {

    DriverMapper INSTANCE = Mappers.getMapper(DriverMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Driver toEntity(DriverRequest driverRequest);

    // --- CORRECTED ---
    // The incorrect @Mapping was removed from this method.
    // MapStruct will now correctly map entity.isAvailable to response.isAvailable by default.
    DriverResponse toResponse(Driver driver);

    List<DriverResponse> toResponseList(List<Driver> drivers);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(DriverRequest driverRequest, @MappingTarget Driver driver);
}