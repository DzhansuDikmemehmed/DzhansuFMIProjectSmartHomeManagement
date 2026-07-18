package org.fmi.SmartHomeDeviceManagementSystem.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.DeviceUsageEventDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.DeviceUsageStatisticsResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceUsageStatisticsMapper;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceUsageStatisticsMapperImpl;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType.ON;
import static org.assertj.core.api.Assertions.assertThat;

public class DeviceUsageStatisticsMapperTest {

    private final DeviceUsageStatisticsMapper deviceUsageStatisticsMapper = new DeviceUsageStatisticsMapperImpl();

    @Test
    void testToDeviceStatistics_shouldMapToDeviceStatistics_whenMapping() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        DeviceUsageEventDTO deviceUsageEventDTO = new DeviceUsageEventDTO(
                deviceId,
                LocalDateTime.of(2025, 10, 27, 12, 0),
                ON,
                5.0,
                Duration.ofHours(2)
        );

        //When
        DeviceStatistics deviceStatistics = deviceUsageStatisticsMapper.toDeviceStatistics(deviceUsageEventDTO, device);

        //Then
        assertThat(deviceStatistics.getDevice()).isEqualTo(device);
        assertThat(deviceStatistics.getId()).isNull();
        assertThat(deviceStatistics.getEnergyConsumption()).isEqualTo(deviceUsageEventDTO.energyConsumption());
        assertThat(deviceStatistics.getRuntime()).isEqualTo(deviceUsageEventDTO.runtime());
        assertThat(deviceStatistics.getOperationType()).isEqualTo(deviceUsageEventDTO.operationType());
    }

    @Test
    void testToResponse_shouldMapToResponse_whenMapping() {
        //Given
        Device device = new Device();
        device.setDeviceType(DeviceType.LOCK);
        device.setName("Lock");
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setDevice(device);
        deviceStatistics.setEnergyConsumption(12.0);
        deviceStatistics.setOperationType(ON);

        //When
        DeviceUsageStatisticsResponseDTO response = deviceUsageStatisticsMapper.toResponse(deviceStatistics);

        //Then
        assertThat(response.deviceName()).isEqualTo(device.getName());
        assertThat(response.deviceType()).isEqualTo(device.getDeviceType());
        assertThat(response.energyConsumption()).isEqualTo(deviceStatistics.getEnergyConsumption());
    }

    @Test
    void testToResponse_shouldHandleNullDevices_whenMapping() {
        //Given
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setDevice(null);
        deviceStatistics.setRuntime(Duration.ofDays(3));
        deviceStatistics.setOperationType(ON);
        deviceStatistics.setEnergyConsumption(12.3);

        //When
        DeviceUsageStatisticsResponseDTO response = deviceUsageStatisticsMapper.toResponse(deviceStatistics);

        //Then
        assertThat(response.deviceType()).isNull();
        assertThat(response.deviceName()).isNull();
    }
}
