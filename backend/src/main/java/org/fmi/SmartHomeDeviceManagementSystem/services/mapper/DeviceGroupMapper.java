package org.fmi.SmartHomeDeviceManagementSystem.services.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupUpdateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

/**
 * Mapper interface for converting between {@link DeviceGroup} entities and
 * DeviceGroup-related DTOs in the Smart Home Device Management System.
 * <p>
 * This mapper uses MapStruct to automatically generate the implementation
 * for mapping fields between dto-s.
 * </p>
 */
@Mapper(componentModel = "spring")
public interface DeviceGroupMapper {

    DeviceGroup toDeviceGroup(DeviceGroupCreateDTO deviceGroupCreateDTO);

    @Mapping(target = "locationName", expression = "java(deviceGroup.getLocation() != null ? deviceGroup.getLocation().getName() : null)")
    @Mapping(target = "deviceNames", source = "devices", qualifiedByName = "mapDeviceToNames")
    DeviceGroupResponseDTO toDeviceGroupResponse(DeviceGroup deviceGroup);

    @Named("mapDeviceToNames")
    default List<String> mapDeviceToNames(List<Device> devices) {
        if (devices == null) {
            return List.of();
        }
        return devices
                .stream()
                .filter(d -> d != null && d.getName() != null)
                .map(Device::getName)
                .toList();
    }

    @Mapping(target = "location", ignore = true)
    @Mapping(target = "devices", ignore = true)
    void toDeviceGroupUpdateDTO(DeviceGroupUpdateDTO deviceGroupUpdateDTO, @MappingTarget DeviceGroup deviceGroup);
}
