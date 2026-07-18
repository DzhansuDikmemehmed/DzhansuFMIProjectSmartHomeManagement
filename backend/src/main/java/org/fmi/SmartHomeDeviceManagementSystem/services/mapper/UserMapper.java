package org.fmi.SmartHomeDeviceManagementSystem.services.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.User;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.UserResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.RegisterRequestDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "password", ignore = true)
    User toUser(RegisterRequestDTO dto);

    @Mapping(target = "roles", expression = "java(user.getRoles().stream().map(r-> r.getName().name()).collect(java.util.stream.Collectors.toSet()))")
    UserResponseDTO toResponseDTO(User user);
}
