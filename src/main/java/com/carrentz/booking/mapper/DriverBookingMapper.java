package com.carrentz.booking.mapper;

import com.carrentz.booking.dto.DriverBookingResponse;
import com.carrentz.booking.entity.DriverBooking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { com.carrentz.driver.mapper.DriverMapper.class })
public interface DriverBookingMapper {

    @Mapping(source = "user.id", target = "userId")
    DriverBookingResponse toResponse(DriverBooking driverBooking);
}