package org.fmi.SmartHomeDeviceManagementSystem.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Location;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceGroupMapper;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceGroupMapperImpl;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class DeviceGroupMapperTest {

    private DeviceGroupMapper deviceGroupMapper = new DeviceGroupMapperImpl();

    @Test
    void testToDeviceGroup_shouldMapToDeviceGroup_whenGivenDeviceGroupCreateDTO() {
        //Given
        DeviceGroupCreateDTO deviceGroupCreateDTO = new DeviceGroupCreateDTO(
                "Living Room Lights",
                "Group for all living room lights",
                UUID.randomUUID(),
                List.of(UUID.randomUUID(), UUID.randomUUID())
        );

        //When
        DeviceGroup mapperDeviceGroup = deviceGroupMapper.toDeviceGroup(deviceGroupCreateDTO);

        //Then
        assertThat(mapperDeviceGroup).isNotNull();
        assertThat(mapperDeviceGroup.getName()).isEqualTo(deviceGroupCreateDTO.name());
        assertThat(mapperDeviceGroup.getDescription()).isEqualTo(deviceGroupCreateDTO.description());
        assertThat(mapperDeviceGroup.getLocation()).isNull();
    }

    @Test
    void testToDeviceGroupResponse_shouldMapToResponse_whenGivenDeviceGroup(){
        //Given
        Location location = new Location();
        location.setName("Living Room");
        Device firstDevice = new Device();
        firstDevice.setName("Ceiling Lamp");
        Device secondDevice = new Device();
        secondDevice.setName("LED Strip");
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(UUID.randomUUID());
        deviceGroup.setName("Living Room Lights");
        deviceGroup.setDescription("Controls all smart lights in the living room.");
        deviceGroup.setLocation(location);
        deviceGroup.setDevices(List.of(firstDevice, secondDevice));

        //When
        DeviceGroupResponseDTO deviceGroupResponse = deviceGroupMapper.toDeviceGroupResponse(deviceGroup);

        //Then
        assertThat(deviceGroupResponse.name()).isEqualTo(deviceGroup.getName());
        assertThat(deviceGroupResponse.locationName()).isEqualTo("Living Room");
        assertThat(deviceGroupResponse.deviceNames()).containsExactlyInAnyOrder("Ceiling Lamp", "LED Strip");
    }

    @Test
    void testToDeviceGroupResponse_shouldMapNullLocationName_whenMapping(){
        //Given
        Device device = new Device();
        device.setName("LED Strip");
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setDevices(List.of(device));
        deviceGroup.setName("Test Group");
        deviceGroup.setLocation(null);

        //When
        DeviceGroupResponseDTO deviceGroupResponse = deviceGroupMapper.toDeviceGroupResponse(deviceGroup);

        //Then
        assertThat(deviceGroupResponse.locationName()).isNull();
        assertThat(deviceGroupResponse.deviceNames()).containsExactly("LED Strip");
    }

    @Test
    void testMapDeviceToNames_shouldIgnoreDevicesWithNullName_whenToDeviceGroupResponse(){
        //Given
        DeviceGroup deviceGroup = new DeviceGroup();
        Device device = new Device();
        device.setName(null);
        deviceGroup.setDevices(List.of(device));
        deviceGroup.setName("Test group");

        //When
        DeviceGroupResponseDTO deviceGroupResponse = deviceGroupMapper.toDeviceGroupResponse(deviceGroup);

        //Then
        assertThat(deviceGroupResponse.deviceNames()).isEmpty();
    }

    @Test
    void testToDeviceGroupUpdateDTO_shouldMap_whenMapping(){
        //Given
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = new DeviceGroupUpdateDTO(
                "Controls all smart lights in the living room.",
                UUID.randomUUID(),
                List.of(UUID.randomUUID(), UUID.randomUUID())
        );
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setName("Living Room Lights");
        deviceGroup.setDescription("Old description with outdated info about the devices.");
        deviceGroup.setDevices(List.of());
        deviceGroup.setLocation(null);

        //When
        deviceGroupMapper.toDeviceGroupUpdateDTO(deviceGroupUpdateDTO, deviceGroup);

        //Then
        assertThat(deviceGroup.getDescription()).isEqualTo(deviceGroupUpdateDTO.description());
        assertThat(deviceGroup.getLocation()).isNull();
        assertThat(deviceGroup.getDevices()).isEmpty();
    }
}
