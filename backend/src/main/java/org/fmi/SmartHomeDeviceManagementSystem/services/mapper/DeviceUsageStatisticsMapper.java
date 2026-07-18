package org.fmi.SmartHomeDeviceManagementSystem.services.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.DeviceUsageEventDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.DeviceUsageStatisticsResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeviceUsageStatisticsMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "device", source = "device")
    DeviceStatistics toDeviceStatistics(DeviceUsageEventDTO deviceUsageEventDTO, Device device);

    @Mapping(target = "deviceName", expression = "java(deviceStatistics.getDevice() != null ? deviceStatistics.getDevice().getName() : null)")
    @Mapping(target = "deviceType", expression = "java(deviceStatistics.getDevice() != null ? deviceStatistics.getDevice().getDeviceType() : null)")
    DeviceUsageStatisticsResponseDTO toResponse(DeviceStatistics deviceStatistics);
}
