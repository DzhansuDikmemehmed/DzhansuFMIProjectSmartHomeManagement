package org.fmi.SmartHomeDeviceManagementSystem.services;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.ACTIVE;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.INACTIVE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Location;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceGroupRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceUsageStatisticsRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.LocationRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.GroupStatisticsDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.*;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceGroupMapper;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.*;

@ExtendWith(MockitoExtension.class)
public class DeviceGroupServiceTest {

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private DeviceGroupRepository deviceGroupRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private DeviceGroupMapper deviceGroupMapper;

    @Mock
    private DeviceService deviceService;

    @Mock
    private DeviceUsageStatisticsRepository deviceUsageStatisticsRepository;

    @Mock
    private DeviceMapper deviceMapper;

    @InjectMocks
    private DeviceGroupService deviceGroupService;

    @Test
    void testCreateDeviceGroup_shouldCreateGroup_whenNotNull() {
        //Given
        UUID locationId = UUID.randomUUID();
        DeviceGroupCreateDTO deviceGroupCreateDTO = createDeviceGroupCreateDTO(locationId);
        Location location = createDefaultLocation(locationId);
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setName(deviceGroupCreateDTO.name());
        DeviceGroup saved = new DeviceGroup();
        saved.setId(UUID.randomUUID());
        saved.setName(deviceGroupCreateDTO.name());
        DeviceGroupResponseDTO deviceGroupResponseDTO = new DeviceGroupResponseDTO(
                saved.getId(), saved.getName(), null, null, List.of()
        );
        when(locationRepository.findById(locationId)).thenReturn(Optional.of(location));
        when(deviceGroupMapper.toDeviceGroup(deviceGroupCreateDTO)).thenReturn(deviceGroup);
        when(deviceGroupRepository.save(deviceGroup)).thenReturn(saved);
        when(deviceGroupMapper.toDeviceGroupResponse(saved)).thenReturn(deviceGroupResponseDTO);

        //When
        DeviceGroupResponseDTO result = deviceGroupService.createDeviceGroup(deviceGroupCreateDTO);

        //Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(saved.getName());
        assertThat(result.id()).isEqualTo(saved.getId());
        assertThat(deviceGroup.getLocation()).isEqualTo(location);

        verify(deviceGroupRepository).save(deviceGroup);
    }

    @Test
    void testCreateDeviceGroup_shouldThrowException_whenLocationNotFound() {
        //Given
        UUID locationId = UUID.randomUUID();
        DeviceGroupCreateDTO deviceGroupCreateDTO = createDeviceGroupCreateDTO(locationId);
        DeviceGroup mappedDeviceGroup = new DeviceGroup();
        mappedDeviceGroup.setId(UUID.randomUUID());
        mappedDeviceGroup.setName(deviceGroupCreateDTO.name());
        when(locationRepository.findById(locationId)).thenReturn(Optional.empty());
        when(deviceGroupMapper.toDeviceGroup(deviceGroupCreateDTO)).thenReturn(mappedDeviceGroup);

        //When Then
        assertThatThrownBy(() -> deviceGroupService.createDeviceGroup(deviceGroupCreateDTO))
                .isInstanceOf(LocationNotFoundException.class)
                .hasMessage("Location not found with ID:" + locationId);
    }

    @Test
    void testCreateDeviceGroup_shouldAssignDevices_whenDevicesProvided() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        DeviceGroupCreateDTO deviceGroupCreateDTO = new DeviceGroupCreateDTO(
                "Kitchen Lights",
                "Kitchen lights including ceiling and ambient strips for the kitchen area.",
                null,
                List.of(deviceId)
        );
        DeviceGroup mappedDeviceGroup = new DeviceGroup();
        DeviceGroup saved = new DeviceGroup();
        saved.setId(UUID.randomUUID());
        DeviceGroupResponseDTO deviceResponseDTO = new DeviceGroupResponseDTO(
                saved.getId(), null, null, null, List.of()
        );
        when(deviceGroupMapper.toDeviceGroup(deviceGroupCreateDTO)).thenReturn(mappedDeviceGroup);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.save(mappedDeviceGroup)).thenReturn(saved);
        when(deviceGroupMapper.toDeviceGroupResponse(saved)).thenReturn(deviceResponseDTO);

        //When
        DeviceGroupResponseDTO result = deviceGroupService.createDeviceGroup(deviceGroupCreateDTO);

        //Then
        assertThat(mappedDeviceGroup.getDevices()).contains(device);
        assertThat(result.id()).isEqualTo(saved.getId());
        assertThat(result).isNotNull();

        verify(deviceRepository).findById(deviceId);
    }

    @Test
    void testCreateDeviceGroup_shouldThrowException_whenDuplicateDeviceGroupName() {
        //Given
        DeviceGroupCreateDTO deviceGroupCreateDTO = createDeviceGroupCreateDTO(null);
        when(deviceGroupRepository.findByName(deviceGroupCreateDTO.name())).thenReturn(Optional.of(new DeviceGroup()));

        //When Then
        assertThatThrownBy(() -> deviceGroupService.createDeviceGroup(deviceGroupCreateDTO))
                .isInstanceOf(DuplicateDeviceGroupException.class)
                .hasMessage( "Device Group with name '" + deviceGroupCreateDTO.name() + "' already exists.");
    }

    @Test
    void testCreateDeviceGroup_shouldThrowException_whenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        DeviceGroupCreateDTO deviceGroupCreateDTO = new DeviceGroupCreateDTO(
                "Duplicate Group",
                "This description is long enough to satisfy validation rules.",
                null,
                List.of(deviceId)
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.createDeviceGroup(deviceGroupCreateDTO))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testUpdateDeviceGroup_shouldUpdate_whenValidData() {
        //Given
        UUID locationId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        Location location = createDefaultLocation(locationId);
        location.setName("Living Room");
        Device device = new Device();
        device.setId(deviceId);
        device.setName("Lamp");
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = new DeviceGroupUpdateDTO(
                "Updated description",
                locationId,
                List.of(deviceId)
        );
        DeviceGroup existingGroup = new DeviceGroup();
        existingGroup.setId(groupId);
        existingGroup.setDescription("Old group");
        DeviceGroup newGroup = new DeviceGroup();
        newGroup.setDescription(deviceGroupUpdateDTO.description());
        newGroup.setId(groupId);
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(existingGroup));
        when(locationRepository.findById(locationId)).thenReturn(Optional.of(location));
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.save(existingGroup)).thenReturn(newGroup);
        when(deviceGroupMapper.toDeviceGroupResponse(newGroup)).thenReturn(
                new DeviceGroupResponseDTO(
                        groupId, null, deviceGroupUpdateDTO.description(), location.getName(), List.of(device.getName())
                )
        );

        //When
        DeviceGroupResponseDTO deviceGroupResponseDTO = deviceGroupService.updateDeviceGroup(groupId, deviceGroupUpdateDTO);

        //Then
        assertThat(deviceGroupResponseDTO.description()).isEqualTo("Updated description");
        assertThat(deviceGroupResponseDTO.locationName()).isEqualTo(location.getName());
        verify(deviceGroupRepository).save(existingGroup);
    }

    @Test
    void testUpdateDeviceGroup_shouldThrowException_whenGroupNotFound() {
        //Given
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = new DeviceGroupUpdateDTO(
                "Updated description",
                null,
                List.of()
        );
        UUID groupId = UUID.randomUUID();
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.updateDeviceGroup(groupId, deviceGroupUpdateDTO))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Device group not found");
    }

    @Test
    void testUpdateDeviceGroup_shouldThrowException_whenLocationNotFound() {
        //Given
        UUID locationId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(groupId);
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = new DeviceGroupUpdateDTO(
                "Updated description",
                locationId,
                List.of()
        );
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(locationRepository.findById(locationId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.updateDeviceGroup(groupId, deviceGroupUpdateDTO))
                .isInstanceOf(LocationNotFoundException.class)
                .hasMessage("Location not found with ID:" + locationId);
    }

    @Test
    void testUpdateDeviceGroup_shouldAssignDevicesCorrectly_whenNotAlreadyPresent() {
        //Given
        DeviceGroup deviceGroup = createDeviceGroup(UUID.randomUUID(), new ArrayList<>());
        Device firstDevice = new Device();
        firstDevice.setId(UUID.randomUUID());
        firstDevice.setDeviceGroups(new ArrayList<>());
        Device secondDevice = new Device();
        secondDevice.setId(UUID.randomUUID());
        secondDevice.setDeviceGroups(new ArrayList<>());
        DeviceGroupUpdateDTO deviceUpdateDTO = new DeviceGroupUpdateDTO(
                "Updated description",
                null,
                List.of(firstDevice.getId(), secondDevice.getId())
        );
        when(deviceRepository.findById(firstDevice.getId())).thenReturn(Optional.of(firstDevice));
        when(deviceRepository.findById(secondDevice.getId())).thenReturn(Optional.of(secondDevice));
        when(deviceGroupRepository.findById(deviceGroup.getId())).thenReturn(Optional.of(deviceGroup));
        doNothing().when(deviceGroupMapper).toDeviceGroupUpdateDTO(deviceUpdateDTO, deviceGroup);
        when(deviceGroupRepository.save(deviceGroup)).thenReturn(deviceGroup);
        when(deviceGroupMapper.toDeviceGroupResponse(deviceGroup)).thenReturn(new DeviceGroupResponseDTO(
                deviceGroup.getId(),
                null,
                null,
                null, List.of()
        ));

        //When
        DeviceGroupResponseDTO deviceGroupResponseDTO = deviceGroupService.updateDeviceGroup(deviceGroup.getId(), deviceUpdateDTO);

        //Then
        assertThat(deviceGroup.getDevices()).contains(firstDevice, secondDevice);
        assertThat(deviceGroupResponseDTO).isNotNull();
        verify(deviceGroupRepository).save(deviceGroup);
    }

    @Test
    void testUpdateDeviceGroup_shouldThrowException_whenAssigningNonExistingDevice() {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = new DeviceGroupUpdateDTO(
                "Updated description",
                null,
                List.of(deviceId)
        );
        DeviceGroup deviceGroup = createDeviceGroup(UUID.randomUUID(), new ArrayList<>());
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());
        when(deviceGroupRepository.findById(deviceGroup.getId())).thenReturn(Optional.of(deviceGroup));

        //When Then
        assertThatThrownBy(() -> deviceGroupService.updateDeviceGroup(deviceGroup.getId(), deviceGroupUpdateDTO))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testUpdateDeviceGroup_shouldNotAssignDuplicateDevices_whenAlreadyExists() {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = new DeviceGroupUpdateDTO(
                "Valid description.",
                null,
                List.of(deviceId)
        );
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceGroups(new ArrayList<>());
        DeviceGroup deviceGroup = createDeviceGroup(UUID.randomUUID(), new ArrayList<>());
        deviceGroup.getDevices().add(device);
        device.getDeviceGroups().add(deviceGroup);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.findById(deviceGroup.getId())).thenReturn(Optional.of(deviceGroup));
        doNothing().when(deviceGroupMapper).toDeviceGroupUpdateDTO(deviceGroupUpdateDTO, deviceGroup);
        when(deviceGroupRepository.save(deviceGroup)).thenReturn(deviceGroup);
        when(deviceGroupMapper.toDeviceGroupResponse(deviceGroup)).thenReturn(new DeviceGroupResponseDTO(
                deviceGroup.getId(),
                null,
                "Valid description.",
                null,
                List.of()
        ));

        //When
        DeviceGroupResponseDTO deviceGroupResponseDTO = deviceGroupService.updateDeviceGroup(deviceGroup.getId(), deviceGroupUpdateDTO);

        //Then
        assertThat(deviceGroup.getDevices()).containsExactly(device);
        assertThat(deviceGroup.getDevices()).hasSize(1);

        verify(deviceGroupRepository).findById(deviceGroup.getId());
        verify(deviceGroupMapper).toDeviceGroupResponse(deviceGroup);
    }

    @Test
    void testGetAllDeviceGroups_shouldReturnAllDevices_whenGetAll() {
        //Given
        DeviceGroup firstDeviceGroup = new DeviceGroup();
        firstDeviceGroup.setId(UUID.randomUUID());
        DeviceGroup secondDeviceGroup = new DeviceGroup();
        secondDeviceGroup.setId(UUID.randomUUID());
        DeviceGroupResponseDTO firstDeviceGroupResponseDTO = new DeviceGroupResponseDTO(
                firstDeviceGroup.getId(),
                "Living room lights",
                "Description for living room devices",
                null,
                List.of()
        );
        DeviceGroupResponseDTO secondDeviceGroupResponseDTO = new DeviceGroupResponseDTO(
                firstDeviceGroup.getId(),
                "Living room plugs",
                "Description for living room devices",
                null,
                List.of()
        );
        when(deviceGroupRepository.findAll()).thenReturn(List.of(firstDeviceGroup, secondDeviceGroup));
        when(deviceGroupMapper.toDeviceGroupResponse(firstDeviceGroup)).thenReturn(firstDeviceGroupResponseDTO);
        when(deviceGroupMapper.toDeviceGroupResponse(secondDeviceGroup)).thenReturn(secondDeviceGroupResponseDTO);

        //When
        List<DeviceGroupResponseDTO> allDeviceGroups = deviceGroupService.getAllDeviceGroups();

        //Then
        assertThat(allDeviceGroups).contains(firstDeviceGroupResponseDTO, secondDeviceGroupResponseDTO);

        verify(deviceGroupRepository).findAll();
        verify(deviceGroupMapper).toDeviceGroupResponse(firstDeviceGroup);
    }

    @Test
    void testGetAllDeviceGroups_shouldReturnEmptyList_whenNoGroupExists() {
        //Given
        when(deviceGroupRepository.findAll()).thenReturn(List.of());

        //When
        List<DeviceGroupResponseDTO> allDeviceGroups = deviceGroupService.getAllDeviceGroups();

        //Then
        assertThat(allDeviceGroups).isEmpty();
        verify(deviceGroupRepository).findAll();
    }

    @Test
    void testGetDeviceGroupById_shouldReturnResponse_whenGroupExists() {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(groupId);
        DeviceGroupResponseDTO deviceGroupResponseDTO = new DeviceGroupResponseDTO(
                groupId, null, null, null, List.of()
        );
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(deviceGroupMapper.toDeviceGroupResponse(deviceGroup)).thenReturn(deviceGroupResponseDTO);

        //When
        DeviceGroupResponseDTO deviceGroupById = deviceGroupService.getDeviceGroupById(groupId);

        //Then
        assertThat(deviceGroupById.id()).isEqualTo(groupId);

        verify(deviceGroupRepository).findById(groupId);
        verify(deviceGroupMapper).toDeviceGroupResponse(deviceGroup);
    }

    @Test
    void testGetDeviceGroupById_shouldThrowException_whenGroupNotExists() {
        //Given
        UUID groupId = UUID.randomUUID();
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.getDeviceGroupById(groupId))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Device group not found");
    }

    @Test
    void testDeleteDeviceGroup_shouldRemoveGroupFromDevice_whenDeleteGroup() {
        //Given
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(UUID.randomUUID());
        Device firstDevice = new Device();
        firstDevice.setDeviceGroups(new ArrayList<>(List.of(deviceGroup)));
        Device secondDevice = new Device();
        secondDevice.setDeviceGroups(new ArrayList<>(List.of(deviceGroup)));
        deviceGroup.setDevices(new ArrayList<>(List.of(firstDevice, secondDevice)));
        when(deviceGroupRepository.findById(deviceGroup.getId())).thenReturn(Optional.of(deviceGroup));

        //When
        deviceGroupService.deleteDeviceGroup(deviceGroup.getId());

        //Then
        assertThat(firstDevice.getDeviceGroups()).isEmpty();
        assertThat(secondDevice.getDeviceGroups()).doesNotContain(deviceGroup);
    }

    @Test
    void testDeleteDeviceGroup_shouldThrowException_whenDeviceGroupNotFound() {
        //Given
        UUID fakeId = UUID.randomUUID();
        when(deviceGroupRepository.findById(fakeId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.deleteDeviceGroup(fakeId))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Device group not found");
    }

    @Test
    void testActivateAllDevices_shouldActivateAll_whenActivating() {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(groupId);
        Device firstDevice = new Device();
        firstDevice.setId(UUID.randomUUID());
        firstDevice.setDeviceGroups(new ArrayList<>(List.of(deviceGroup)));
        Device secondDevice = new Device();
        secondDevice.setId(UUID.randomUUID());
        secondDevice.setDeviceGroups(new ArrayList<>(List.of(deviceGroup)));
        deviceGroup.setDevices(new ArrayList<>(List.of(firstDevice, secondDevice)));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));

        //When
        deviceGroupService.activateAllDevices(groupId);

        //Then
        verify(deviceService).updateStatus(firstDevice.getId(), ACTIVE);
        verify(deviceService).updateStatus(secondDevice.getId(), ACTIVE);
    }

    @Test
    void testActivateAllDevices_shouldThrowException_whenDeviceGroupNotFound() {
        //Given
        UUID fakeId = UUID.randomUUID();
        when(deviceGroupRepository.findById(fakeId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.activateAllDevices(fakeId))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Device group not found.");
    }

    @Test
    void testActivateAllDevices_shouldDoNothing_whenGroupHasNoDevices() {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroup deviceGroup = createDeviceGroup(groupId, List.of());
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));

        //When
        deviceGroupService.activateAllDevices(groupId);

        //Then
        verify(deviceService, never()).updateStatus(any(), any());
    }

    @Test
    void testDeactivateAllDevices_shouldDoNothing_whenGroupsHasNoDevices() {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroup deviceGroup = createDeviceGroup(groupId, List.of());
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));

        //When
        deviceGroupService.deactivateAllDevices(groupId);

        //Then
        verify(deviceService, never()).updateStatus(any(), any());
    }

    @Test
    void testDeactivateAllDevices_shouldDeactivateDevices_whenDeactivating() {
        //Given
        UUID deviceGroupId = UUID.randomUUID();
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(deviceGroupId);
        Device firstDevice = new Device();
        firstDevice.setId(UUID.randomUUID());
        Device secondDevice = new Device();
        secondDevice.setId(UUID.randomUUID());
        deviceGroup.setDevices(new ArrayList<>(List.of(firstDevice, secondDevice)));
        when(deviceGroupRepository.findById(deviceGroupId)).thenReturn(Optional.of(deviceGroup));

        //When
        deviceGroupService.deactivateAllDevices(deviceGroupId);

        //Then
        verify(deviceService).updateStatus(firstDevice.getId(), INACTIVE);
        verify(deviceService).updateStatus(secondDevice.getId(), INACTIVE);
    }

    @Test
    void testDeactivateAllDevices_shouldThrowException_whenDeviceGroupNotFound() {
        //Given
        UUID fakeId = UUID.randomUUID();
        when(deviceGroupRepository.findById(fakeId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.deactivateAllDevices(fakeId))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Device group not found");
    }

    @Test
    void testCalculateGroupStatistics_shouldReturnCorrectValues_whenGroupExists() {
        //Given
        UUID groupId = UUID.randomUUID();
        Device firstDevice = createDevice(UUID.randomUUID(), ACTIVE);
        Device secondDevice = createDevice(UUID.randomUUID(), INACTIVE);
        DeviceGroup deviceGroup = createDeviceGroup(groupId, new ArrayList<>(List.of(firstDevice, secondDevice)));
        DeviceStatistics firstDeviceStatistics = new DeviceStatistics();
        firstDeviceStatistics.setEnergyConsumption(6.0);
        firstDeviceStatistics.setDevice(firstDevice);
        firstDeviceStatistics.setRuntime(Duration.ofMinutes(120));
        DeviceStatistics secondDeviceStatistics = new DeviceStatistics();
        secondDeviceStatistics.setDevice(secondDevice);
        secondDeviceStatistics.setEnergyConsumption(10.5);
        secondDeviceStatistics.setRuntime(Duration.ofMinutes(120));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(deviceUsageStatisticsRepository.findAllByDeviceIn(deviceGroup.getDevices()))
                .thenReturn(List.of(firstDeviceStatistics, secondDeviceStatistics));

        //When
        GroupStatisticsDTO groupStatisticsDTO = deviceGroupService.calculateGroupStatistics(groupId);

        //Then
        assertThat(groupStatisticsDTO.totalDevices()).isEqualTo(2);
        assertThat(groupStatisticsDTO.activeDevices()).isEqualTo(1);
        assertThat(groupStatisticsDTO.totalEnergyConsumption()).isEqualTo(16.5);
        assertThat(groupStatisticsDTO.averageRuntimeInMinutes()).isEqualTo(120);
    }

    @Test
    void testCalculateGroupStatistics_shouldThrowException_whenGroupNotExists() {
        //Given
        UUID fakeId = UUID.randomUUID();
        when(deviceGroupRepository.findById(fakeId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceGroupService.calculateGroupStatistics(fakeId))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Device group not found");
    }

    @Test
    void testCalculateGroupStatistics_shouldHandleNullValues_whenNull() {
        //Given
        UUID groupId = UUID.randomUUID();
        Device device = createDevice(UUID.randomUUID(), ACTIVE);
        DeviceGroup deviceGroup = createDeviceGroup(groupId, List.of(device));
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setRuntime(null);
        deviceStatistics.setEnergyConsumption(null);
        deviceStatistics.setDevice(device);
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(deviceUsageStatisticsRepository.findAllByDeviceIn(List.of(device)))
                .thenReturn(List.of(deviceStatistics));

        //When
        GroupStatisticsDTO groupStatisticsDTO = deviceGroupService.calculateGroupStatistics(groupId);

        //Then
        assertThat(groupStatisticsDTO.averageRuntimeInMinutes()).isEqualTo(0.0);
        assertThat(groupStatisticsDTO.totalEnergyConsumption()).isEqualTo(0.0);
        assertThat(groupStatisticsDTO.activeDevices()).isEqualTo(1);
        assertThat(groupStatisticsDTO.totalDevices()).isEqualTo(1);
    }

    @Test
    void testDeleteDeviceFromGroup_shouldDeleteSuccessfully_whenExists() {
        //Given
        UUID groupId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        DeviceGroup deviceGroup = createDeviceGroup(groupId, new ArrayList<>(List.of(device)));
        device.setDeviceGroups(new ArrayList<>(List.of(deviceGroup)));
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));

        //When
        deviceGroupService.deleteDeviceFromGroup(groupId, deviceId);

        //Then
        assertThat(deviceGroup.getDevices()).doesNotContain(device);
        assertThat(device.getDeviceGroups()).doesNotContain(deviceGroup);

        verify(deviceGroupRepository).findById(groupId);
        verify(deviceGroupRepository).save(deviceGroup);
        verify(deviceRepository).save(device);
    }

    @Test
    void testDeleteDeviceFromGroup_shouldThrowException_whenDeviceNotInGroup() {
        //Given
        UUID deviceGroupId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        DeviceGroup deviceGroup = createDeviceGroup(deviceGroupId, new ArrayList<>());
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.findById(deviceGroupId)).thenReturn(Optional.of(deviceGroup));

        //When Then
        assertThatThrownBy(() -> deviceGroupService.deleteDeviceFromGroup(deviceGroupId, deviceId))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device is not part of this group");

        verify(deviceRepository, never()).save(any());
        verify(deviceGroupRepository, never()).save(any());
    }

    @Test
    void testAddDevicesToTheGroup_shouldAdd_whenExists() {
        //Given
        UUID deviceId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        DeviceGroup deviceGroup = createDeviceGroup(groupId, new ArrayList<>());
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceGroups(new ArrayList<>());
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(deviceGroupRepository.save(deviceGroup)).thenReturn(deviceGroup);
        when(deviceGroupMapper.toDeviceGroupResponse(deviceGroup)).thenReturn(
                new DeviceGroupResponseDTO(
                        groupId, "Test group", null, null, List.of()
                )
        );

        //When
        DeviceGroupResponseDTO deviceGroupResponseDTO = deviceGroupService.addDevicesToGroup(groupId, List.of(deviceId));

        //Then
        assertThat(deviceGroup.getDevices()).contains(device);
        assertThat(device.getDeviceGroups()).contains(deviceGroup);
        assertThat(deviceGroupResponseDTO).isNotNull();

        verify(deviceGroupRepository).save(deviceGroup);
    }

    @Test
    void testAddDevicesToTheGroup_shouldThrowException_whenDeviceIdsListEmpty(){
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroup deviceGroup = createDeviceGroup(groupId, List.of());
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));

        //When Then
        assertThatThrownBy(()-> deviceGroupService.addDevicesToGroup(groupId, List.of()))
                .isInstanceOf(InvalidDeviceListException.class)
                .hasMessage("Device ID list cannot be empty");
    }

    @Test
    void testGetDevicesExits(){
        //Given
        Device device = new Device();
        device.setId(UUID.randomUUID());
        device.setName("Living Room Light");
        DeviceResponseDTO dto = new DeviceResponseDTO(
                device.getId(),
                device.getName(),
                null,
                null,
                "Philips",
                "v1.0",
                null,
                "192.168.0.10",
                "00:AA:BB:CC:DD:EE",
                "Living Room",
                List.of("Lights"),
                null,
                List.of()
        );
        String groupName = "Lights";
        when(deviceGroupRepository.findDevicesByGroupName(groupName))
                .thenReturn(List.of(device));
        when(deviceMapper.toResponseDto(device)).thenReturn(dto);

        //When
        List<DeviceResponseDTO> allGroupsByGroupName = deviceGroupService.getDevicesByGroupName(groupName);

        //Then
        assertThat(allGroupsByGroupName.getFirst().groupNames()).contains(groupName);

        verify(deviceGroupRepository).findDevicesByGroupName(groupName);
    }


    private Location createDefaultLocation(UUID locationId) {
        Location location = new Location();
        location.setLocationId(locationId);
        return location;
    }

    private Device createDevice(UUID deviceId, DeviceStatus deviceStatus) {
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceStatus(deviceStatus);
        return device;
    }

    private DeviceGroup createDeviceGroup(UUID groupId, List<Device> devices) {
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(groupId);
        deviceGroup.setDevices(devices);
        return deviceGroup;
    }

    private DeviceGroupCreateDTO createDeviceGroupCreateDTO(UUID locationId) {
        return new DeviceGroupCreateDTO(
                "Living Room Group",
                "This group controls all smart lights in the living room",
                locationId,
                List.of()
        );
    }
}
