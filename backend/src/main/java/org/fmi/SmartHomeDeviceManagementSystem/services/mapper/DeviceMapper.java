package org.fmi.SmartHomeDeviceManagementSystem.services.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceUpdateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.UUID;


/**
 * Mapper interface for converting between {@link Device} entities and
 * Device-related DTOs in the Smart Home Device Management System.
 * <p>
 * This mapper uses MapStruct to automatically generate the implementation
 * for mapping fields between dto-s.
 * </p>
 */
@Mapper(componentModel = "spring")
public interface DeviceMapper {

    Device toDevice(DeviceCreateDTO deviceCreateDTO);

    @Mapping(target = "location", ignore = true)
    @Mapping(target = "deviceGroups", ignore = true)
    void updateDeviceFromDto(DeviceUpdateDTO deviceUpdateDTO, @MappingTarget Device device);

    @Mapping(target = "locationName", expression = "java(device.getLocation() != null ? device.getLocation().getName() : null)")
    @Mapping(target = "groupNames", source = "deviceGroups")
    @Mapping(target = "locationId", expression = "java(device.getLocation() != null ? device.getLocation().getLocationId() : null)")
    @Mapping(target = "groupIds", expression = "java(getGroupIds(device))")
    DeviceResponseDTO toResponseDto(Device device);

    default List<String> mapDeviceGroupsToNames(List<DeviceGroup> deviceGroups){
        if (deviceGroups == null) {
            return List.of();
        }
        return deviceGroups
                .stream()
                .filter(g -> g != null && g.getName() != null)
                .map(DeviceGroup::getName)
                .toList();
    }

    default List<UUID> getGroupIds(Device device) {
        if (device.getDeviceGroups() == null) return List.of();
        List<DeviceGroup> deviceGroups = device.getDeviceGroups();
        return deviceGroups.stream()
                .map(DeviceGroup::getId)
                .toList();
    }
}
