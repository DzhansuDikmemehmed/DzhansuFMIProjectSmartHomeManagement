package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.OFFLINE;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class DeviceRepositoryTest {

    @Autowired
    private DeviceRepository deviceRepository;

    Device device;

    @BeforeEach
    void setUp() {
        //Given
        device = createDevice();
    }

    @Test
    void testSave_shouldSave_whenDeviceProvided() {
        //When
        deviceRepository.save(device);

        //Then
        deviceRepository.findById(device.getId()).orElse(null);
    }

    @Test
    void testDelete_shouldDelete_whenExist() {
        //Given
        deviceRepository.save(device);

        //When
        deviceRepository.deleteById(device.getId());

        //Then
        assertThat(deviceRepository.findById(device.getId())).isEmpty();
    }

    @Test
    void testUpdate_shouldUpdate_whenModify() {
        //Given
        deviceRepository.save(device);

        //When
        device.setName("Lock");

        //Then
        Device updatedDevice = deviceRepository.findById(device.getId()).orElse(null);
        assertThat(updatedDevice).isNotNull();
        assertThat(updatedDevice.getName()).isEqualTo("Lock");
    }

    @Test
    void testFindById_shouldFind_whenProvided() {
        //Given
        deviceRepository.save(device);

        //When
        Device found = deviceRepository.findById(device.getId()).orElse(null);

        //Then
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(device.getId());
    }

    @Test
    void testFindByDeviceType_shouldReturnCorrectSubset_whenMultipleDevicesSaved_() {
        //Given
        deviceRepository.save(device);

        //When
        List<Device> lights = deviceRepository.findByDeviceType(LIGHT);

        //Then
        assertThat(lights).hasSize(1).contains(device);
    }

    @Test
    void testFindByDeviceStatus_shouldReturnOnlyMatchingOnes_whenDevicesWithDifferentStatusesSaved() {
        //Given
        deviceRepository.save(device);

        //When
        List<Device> onlineDevices = deviceRepository.findByDeviceStatus(OFFLINE);

        //Then
        assertThat(onlineDevices).hasSize(1).contains(device);
    }

    private Device createDevice() {
        return Device.builder()
                .deviceStatus(OFFLINE)
                .name("online devices")
                .manufacturer("online cord")
                .ipAddress("192.168.0.3")
                .deviceType(LIGHT)
                .build();
    }
}