package org.fmi.SmartHomeDeviceManagementSystem.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Location;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceMapper;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceMapperImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.ACTIVE;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.INACTIVE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DeviceMapperTest {

    private DeviceMapper deviceMapper = new DeviceMapperImpl();

    @Test
    void testToDevice_shouldMapToDevice_whenMapping() {
        //Given
        DeviceCreateDTO deviceCreateDTO = createCreateDeviceDTO();

        //When
        Device device = deviceMapper.toDevice(deviceCreateDTO);

        //Then
        assertNotNull(device);
        assertThat(device.getName()).isEqualTo(deviceCreateDTO.name());
        assertThat(device.getDeviceType()).isEqualTo(deviceCreateDTO.deviceType());
        assertThat(device.getLocation()).isNull();
    }

    @Test
    void testUpdateDeviceFromDTO_shouldMapToDevice_whenUpdate() {
        //Given
        Device device = new Device();
        device.setName("Old name");
        device.setFirmwareVersion("1.0");
        device.setDeviceStatus(ACTIVE);
        DeviceUpdateDTO deviceUpdateDTO = new DeviceUpdateDTO(
                "New name",
                "Light OOD",
                INACTIVE,
                null,
                "2.0",
                null,
                List.of()
        );

        //When
        deviceMapper.updateDeviceFromDto(deviceUpdateDTO, device);

        //Then
        assertThat(device.getName()).isEqualTo(deviceUpdateDTO.name());
        assertThat(device.getDeviceStatus()).isEqualTo(deviceUpdateDTO.deviceStatus());
        assertThat(device.getInstallationDate()).isEqualTo(deviceUpdateDTO.installationDate());
        assertThat(device.getLocation()).isNull();
        assertThat(device.getDeviceGroups()).isEmpty();
    }

    @Test
    void testMapToResponseDTO_shouldMapToDevice_whenMapping() {
        //Given
        Location location = new Location();
        location.setLocationId(UUID.randomUUID());
        location.setName("Living room");
        DeviceGroup firstDeviceGroup = new DeviceGroup();
        firstDeviceGroup.setName("Group A");
        DeviceGroup secondDeviceGroup = new DeviceGroup();
        secondDeviceGroup.setName("Group B");
        Device device = createDevice(location, firstDeviceGroup, secondDeviceGroup);

        //When
        DeviceResponseDTO responseDto = deviceMapper.toResponseDto(device);

        //Then
        assertThat(responseDto.locationName()).isEqualTo(location.getName());
        assertThat(responseDto.groupNames()).containsExactly("Group A", "Group B");
        assertThat(responseDto.name()).isEqualTo(device.getName());
    }


    @Test
    void testToResponseDtoWithNullLocationAndGroups_shouldReturnNullAndEmptyList_whenMapping() {
        //Given
        Device device = new Device();
        device.setDeviceGroups(null);
        device.setLocation(null);
        device.setName("Lock");

        //When
        DeviceResponseDTO responseDto = deviceMapper.toResponseDto(device);

        //Then
        assertThat(responseDto.locationName()).isNull();
        assertThat(responseDto.groupNames()).isEmpty();
    }

    @Test
    void testMapDeviceGroupsWithNullName_shouldIgnoreNullNames_whenMappingToResponseDto() {
        //Given
        DeviceGroup firstDeviceGroup = new DeviceGroup();
        firstDeviceGroup.setName(null);
        DeviceGroup secondDeviceGroup = new DeviceGroup();
        secondDeviceGroup.setName("Living room");
        Device device = new Device();
        device.setDeviceGroups(List.of(firstDeviceGroup, secondDeviceGroup));

        //When
        DeviceResponseDTO responseDto = deviceMapper.toResponseDto(device);

        //Then
        assertThat(responseDto.groupNames()).containsExactly("Living room");
    }

    @Test
    void testMapDeviceGroupsWithEmptyList_shouldReturnEmptyList_whenMappingToResponseDto() {
        //Given
        Device device = new Device();
        device.setDeviceGroups(null);

        //When
        DeviceResponseDTO responseDto = deviceMapper.toResponseDto(device);

        //Then
        assertThat(responseDto.groupNames()).isEmpty();
    }

    private Device createDevice(Location location, DeviceGroup firstDeviceGroup, DeviceGroup secondDeviceGroup) {
       Device device = new Device();
        device.setName("Smart Light");
        device.setDeviceType(DeviceType.LIGHT);
        device.setDeviceStatus(DeviceStatus.ACTIVE);
        device.setManufacturer("LiliOOD");
        device.setIpAddress("192.168.0.7");
        device.setMacAddress("00:1A:2B:3C:4D:5E");
        device.setLocation(location);
        device.setDeviceGroups(List.of(firstDeviceGroup, secondDeviceGroup));
        return device;
    }
    private DeviceCreateDTO createCreateDeviceDTO() {
        return new DeviceCreateDTO(
                "light",
                DeviceType.LIGHT,
                "LiliOOD",
                ACTIVE,
                UUID.randomUUID(),
                null,
                "192.168.0.7",
                "00:1A:2B:3C:4D:5E",
                null,
                List.of()
        );
    }
}
