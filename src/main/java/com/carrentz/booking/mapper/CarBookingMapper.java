package com.carrentz.booking.mapper;

import com.carrentz.booking.dto.CarBookingResponse;
import com.carrentz.booking.entity.CarBooking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { com.carrentz.vehicle.mapper.VehicleMapper.class })
public interface CarBookingMapper {

    @Mapping(source = "user.id", target = "userId")
    CarBookingResponse toResponse(CarBooking carBooking);
}