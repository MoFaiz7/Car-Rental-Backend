package com.carrentz.user.mapper;

import com.carrentz.user.dto.UserRequest;
import com.carrentz.user.dto.UserResponse;
import com.carrentz.user.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "username", source = "email")
    User toEntity(UserRequest userRequest);

    UserResponse toResponse(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "username", source = "email")
    @Mapping(target = "password", ignore = true) // Never map password during an update
    void updateEntityFromRequest(UserRequest userRequest, @MappingTarget User user);
}
