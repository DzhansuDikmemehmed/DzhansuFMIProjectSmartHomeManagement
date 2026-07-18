package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.LIGHT;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.SPEAKER;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class DeviceGroupRepositoryTest {

    @Autowired
    private DeviceGroupRepository deviceGroupRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    Device device;

    @BeforeEach
    void setUp(){
        //Given
        device = createDevice();
        deviceRepository.save(device);
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setName("Lights");
        deviceGroup.setDevices(List.of(device));
        deviceGroupRepository.save(deviceGroup);
    }

    @Test
    void testFindDevice_shouldFindByDevices_thenReturnGroup() {
        //When
        List<DeviceGroup> byDevicesContaining = deviceGroupRepository.findByDevicesContaining(device);

        //Then
        assertThat(byDevicesContaining.getFirst().getDevices().getFirst()).isEqualTo(device);
        assertThat(byDevicesContaining).isNotEmpty();
    }

    @Test
    void testFindDevice_shouldFindByGroupName_thenReturnDevices(){
        //Given
        Device secondDevice = createSecondDevice();
        deviceRepository.save(secondDevice);
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setName("Speakers");
        deviceGroup.setDevices(List.of(secondDevice));
        deviceGroupRepository.save(deviceGroup);

        //When
        List<Device> lights = deviceGroupRepository.findDevicesByGroupName("Speakers");

        //Then
        assertThat(lights.getFirst().getId())
                .isEqualTo(secondDevice.getId());
        assertThat(lights).isNotEmpty();

    }

    private Device createDevice(){
        return Device.builder()
                .deviceType(LIGHT)
                .name("Light")
                .manufacturer("Light Producer")
                .ipAddress("192.168.0.1")
                .build();
    }

    private Device createSecondDevice(){
        return Device.builder()
                .deviceType(SPEAKER)
                .name("Speaker")
                .manufacturer("Speaker Producer")
                .ipAddress("192.168.0.2")
                .build();
    }
}