package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.SPEAKER;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType.ON;
import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
public class DeviceUsageStatisticsRepositoryTest {

    @Autowired
    private DeviceUsageStatisticsRepository deviceUsageStatisticsRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Test
    void testFindById_shouldFind_whenDeviceStatisticsProvided() {
        //Given
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setEnergyConsumption(12.0);
        deviceStatistics.setOperationType(ON);
        deviceUsageStatisticsRepository.save(deviceStatistics);

        //When
        DeviceStatistics statistics = deviceUsageStatisticsRepository
                .findById(deviceStatistics.getId()).orElse(null);

        //Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getEnergyConsumption()).isEqualTo(12);
        assertThat(statistics.getOperationType()).isEqualTo(ON);
    }

    @Test
    void testFindByDevice_shouldReturnAssociatedDevice_whenDeviceStatisticsExists() {
        //Given
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setTimestamp(LocalDateTime.now());
        Device device = new Device();
        device.setName("speaker is speaking");
        device.setDeviceType(SPEAKER);
        device.setManufacturer("Speak");
        device.setIpAddress("192.168.0.6");
        deviceStatistics.setDevice(device);
        deviceRepository.save(device);
        deviceUsageStatisticsRepository.save(deviceStatistics);

        //When
        List<DeviceStatistics> byDevice = deviceUsageStatisticsRepository.findByDevice(device);

        //Then
        assertThat(byDevice.getFirst().getDevice()).isNotNull();
        assertThat(byDevice.getFirst().getDevice().getName()).isEqualTo("speaker is speaking");
    }
}