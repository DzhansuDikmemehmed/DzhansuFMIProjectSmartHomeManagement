package org.fmi.SmartHomeDeviceManagementSystem.services;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.*;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.LIGHT;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.LOCK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Location;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceGroupRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.LocationRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.FirmwareUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.*;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class DeviceServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private DeviceGroupRepository deviceGroupRepository;

    @Mock
    private DeviceMapper deviceMapper;

    @InjectMocks
    private DeviceService deviceService;

    @Captor
    private ArgumentCaptor<Device> argumentCaptor;

    @Test
    void testCreateDevice_shouldSaveDeviceWithLocationAndGroups_whenNotNull() {
        //Given
        UUID locationId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        DeviceCreateDTO deviceCreateDTO = createDefaultDeviceCreateDTO(locationId, groupId);
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        Location location = createDefaultLocation(locationId);
        DeviceGroup deviceGroup = createDefaultDeviceGroup(groupId);
        Device mappedDevice = new Device();
        Device savedDevice = new Device();
        when(deviceMapper.toDevice(deviceCreateDTO)).thenReturn(mappedDevice);
        when(locationRepository.findById(locationId)).thenReturn(Optional.of(location));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(deviceRepository.save(mappedDevice)).thenReturn(savedDevice);
        when(deviceMapper.toResponseDto(savedDevice)).thenReturn(deviceResponseDTO);

        //When
        DeviceResponseDTO deviceResult = deviceService.createDevice(deviceCreateDTO);

        //Then
        assertThat(deviceResult).isEqualTo(deviceResponseDTO);
        assertThat(mappedDevice.getLocation()).isEqualTo(location);
        assertThat(mappedDevice.getDeviceGroups()).containsExactly(deviceGroup);
        verify(deviceMapper).toDevice(deviceCreateDTO);
        verify(deviceRepository).save(mappedDevice);
        verify(deviceMapper).toResponseDto(savedDevice);
    }

    @Test
    void testCreateDevice_shouldSaveDevice_whenValidIpAndMacAddress() {
        //Given
        DeviceCreateDTO deviceCreateDTO = createDefaultDeviceCreateDTO(null, null);
        Device mappedDevice = new Device();
        Device savedDevice = new Device();
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findByIpAddress(deviceCreateDTO.ipAddress())).thenReturn(Optional.empty());
        when(deviceRepository.findByMacAddress(deviceCreateDTO.macAddress())).thenReturn(Optional.empty());
        when(deviceMapper.toDevice(deviceCreateDTO)).thenReturn(mappedDevice);
        when(deviceRepository.save(mappedDevice)).thenReturn(savedDevice);
        when(deviceMapper.toResponseDto(savedDevice)).thenReturn(deviceResponseDTO);

        //When
        DeviceResponseDTO device = deviceService.createDevice(deviceCreateDTO);

        //Then
        assertThat(device).isSameAs(deviceResponseDTO);
        verify(deviceRepository).findByIpAddress("192.168.0.3");
        verify(deviceRepository).findByMacAddress("00:1A:2B:3C:4D:5E");
        verify(deviceMapper).toDevice(deviceCreateDTO);
        verify(deviceRepository).save(mappedDevice);
        verify(deviceMapper).toResponseDto(savedDevice);
    }

    @Test
    void testCreateDevice_shouldThrowDuplicateDeviceException_whenIpNotUnique() {
        //Given
        DeviceCreateDTO deviceCreateDTO = createDefaultDeviceCreateDTO(null, null);
        when(deviceRepository.findByIpAddress("192.168.0.3")).thenReturn(Optional.of(new Device()));

        //When Then
        assertThatThrownBy(() -> deviceService.createDevice(deviceCreateDTO))
                .isInstanceOf(DuplicateDeviceException.class)
                .hasMessage("Device with this IP address already exists.");
        verify(deviceRepository, times(1)).findByIpAddress("192.168.0.3");
    }

    @Test
    void testCreateDevice_shouldThrowDuplicateDeviceException_whenMacNotUnique() {
        //Given
        DeviceCreateDTO deviceCreateDTO = createDefaultDeviceCreateDTO(null, null);
        when(deviceRepository.findByMacAddress("00:1A:2B:3C:4D:5E")).thenReturn(Optional.of(new Device()));

        //When Then
        assertThatThrownBy(() -> deviceService.createDevice(deviceCreateDTO))
                .isInstanceOf(DuplicateDeviceException.class)
                .hasMessage("Device with this MAC address already exists.");
        verify(deviceRepository, times(1)).findByMacAddress("00:1A:2B:3C:4D:5E");
    }

    @Test
    void testCreateDevice_shouldThrowException_whenLocationNotFound() {
        //Given
        UUID locationId = UUID.randomUUID();
        DeviceCreateDTO deviceCreateDTO = createDefaultDeviceCreateDTO(locationId, null);
        when(deviceMapper.toDevice(deviceCreateDTO)).thenReturn(new Device());
        when(locationRepository.findById(locationId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.createDevice(deviceCreateDTO))
                .isInstanceOf(LocationNotFoundException.class)
                .hasMessage("Location not found for ID: " + locationId);
        verify(deviceMapper, times(1)).toDevice(deviceCreateDTO);
        verify(locationRepository, times(1)).findById(locationId);
    }

    @Test
    void testCreateDevice_shouldThrowException_whenDeviceGroupNotFound() {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceCreateDTO deviceCreateDTO = createDefaultDeviceCreateDTO(null, groupId);
        when(deviceMapper.toDevice(deviceCreateDTO)).thenReturn(new Device());
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.createDevice(deviceCreateDTO))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Group not found.");
        verify(deviceMapper).toDevice(deviceCreateDTO);
        verify(deviceGroupRepository).findById(groupId);
    }

    @Test
    void testGetDeviceById_shouldReturnDeviceResponseDTO_whenNotNull() {
        //Given

        Device device = new Device();
        UUID deviceId = UUID.randomUUID();
        device.setId(deviceId);
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                deviceId,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceMapper.toResponseDto(device)).thenReturn(deviceResponseDTO);

        //When
        DeviceResponseDTO deviceById = deviceService.getDeviceById(deviceId);

        //Then
        assertThat(deviceById).isNotNull();
        assertThat(deviceById.id()).isEqualTo(device.getId());
        verify(deviceRepository).findById(deviceId);

    }

    @Test
    void testGetDeviceById_shouldThrowDeviceNotFoundException_whenNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.getDeviceById(deviceId))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found.");
        verify(deviceRepository, times(1)).findById(deviceId);
    }

    @Test
    void testGetAllDevices_shouldReturnAllDevices_whenGetAll() {
        //Given
        Device firstDevice = new Device();
        firstDevice.setId(UUID.randomUUID());
        Device secondDevice = new Device();
        secondDevice.setId(UUID.randomUUID());
        DeviceResponseDTO firstDeviceResponseDTO = new DeviceResponseDTO(
                firstDevice.getId(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        DeviceResponseDTO secondDeviceResponseDTO = new DeviceResponseDTO(
                secondDevice.getId(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findAll()).thenReturn(List.of(firstDevice, secondDevice));
        when(deviceMapper.toResponseDto(firstDevice)).thenReturn(firstDeviceResponseDTO);
        when(deviceMapper.toResponseDto(secondDevice)).thenReturn(secondDeviceResponseDTO);

        //When
        List<DeviceResponseDTO> allDevices = deviceService.getAllDevices();

        //Then
        assertThat(allDevices).isNotEmpty();
        assertThat(allDevices).extracting(DeviceResponseDTO::id)
                .containsExactly(firstDevice.getId(), secondDevice.getId());
        verify(deviceRepository).findAll();
        verify(deviceMapper).toResponseDto(firstDevice);
        verify(deviceMapper).toResponseDto(secondDevice);
    }

    @Test
    void testDeleteDevice_shouldDelete_whenExists() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        when(deviceRepository.findById(deviceId))
                .thenReturn(Optional.of(device));

        //When
        deviceService.deleteDevice(deviceId);

        //Then
        verify(deviceRepository, times(1)).findById(deviceId);
    }

    @Test
    void testDeleteDevice_shouldThrowException_whenNotExits() {
        //Given
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.deleteDevice(deviceId))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Cannot delete. Device not found with ID: " + deviceId);
        verify(deviceRepository).findById(deviceId);
    }

    @Test
    void testGetAllDevicesFiltered_shouldReturnFilteredDevices_whenGivenStatusAndType() {
        //Given
        Device firstDevice = new Device();
        firstDevice.setDeviceStatus(ACTIVE);
        firstDevice.setDeviceType(LIGHT);
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findByDeviceStatusAndDeviceType(ACTIVE, LIGHT)).thenReturn(List.of(firstDevice));
        when(deviceMapper.toResponseDto(firstDevice)).thenReturn(deviceResponseDTO);

        //When
        List<DeviceResponseDTO> allDevicesFiltered = deviceService.getAllDevicesFiltered(ACTIVE, LIGHT);

        //Then
        assertThat(allDevicesFiltered).isNotEmpty();
        assertThat(allDevicesFiltered.getFirst().id()).isEqualTo(deviceResponseDTO.id());
        verify(deviceRepository).findByDeviceStatusAndDeviceType(ACTIVE, LIGHT);
    }

    @Test
    void testGetAllDevicesFiltered_shouldReturnFilteredDevices_whenGivenStatusAndNullType() {
        //Given
        Device firstDevice = new Device();
        firstDevice.setDeviceStatus(ONLINE);
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                null,
                "Online device",
                null,
                ONLINE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findByDeviceStatus(ONLINE)).thenReturn(List.of(firstDevice));
        when(deviceMapper.toResponseDto(firstDevice)).thenReturn(deviceResponseDTO);

        //When
        List<DeviceResponseDTO> allDevicesFiltered = deviceService.getAllDevicesFiltered(ONLINE, null);

        //Then
        assertThat(allDevicesFiltered).hasSize(1);
        assertThat(allDevicesFiltered.getFirst().deviceStatus()).isEqualTo(ONLINE);
        assertThat(allDevicesFiltered.getFirst().name()).isEqualTo("Online device");
        verify(deviceRepository).findByDeviceStatus(ONLINE);
        verify(deviceMapper).toResponseDto(firstDevice);
    }

    @Test
    void testGetAllDevicesFiltered_shouldReturnFilteredDevices_whenGivenTypeAndNullStatus() {
        //Given
        Device device = new Device();
        device.setDeviceType(LOCK);
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                null,
                null,
                LOCK,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findByDeviceType(LOCK)).thenReturn(List.of(device));
        when(deviceMapper.toResponseDto(device)).thenReturn(deviceResponseDTO);

        //When
        List<DeviceResponseDTO> allDevicesFiltered = deviceService.getAllDevicesFiltered(null, LOCK);

        //Then
        assertThat(allDevicesFiltered).hasSize(1);
        assertThat(allDevicesFiltered.getFirst().deviceType()).isEqualTo(LOCK);
        verify(deviceRepository).findByDeviceType(LOCK);
    }

    @Test
    void testUpdateFirmware_shouldReturnUpdatedDevice_whenUpdate() {
        //Given
        UUID randomId = UUID.randomUUID();
        Device device = createDevice(randomId, "device");
        device.setFirmwareVersion("1.0");
        device.setDeviceStatus(ACTIVE);
        FirmwareUpdateDTO firmwareUpdateDTO = createFirmwareUpdateDTO(randomId, "2.0");
        Device savedDevice = new Device();
        savedDevice.setFirmwareVersion("2.0");
        savedDevice.setDeviceStatus(ACTIVE);
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                null,
                null,
                null,
                ACTIVE,
                null,
                "2.0",
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findById(randomId)).thenReturn(Optional.of(device));
        when(deviceRepository.save(device)).thenReturn(savedDevice);
        when(deviceMapper.toResponseDto(savedDevice)).thenReturn(deviceResponseDTO);

        //When
        DeviceResponseDTO updatedFirmware = deviceService.updateFirmware(firmwareUpdateDTO);

        //Then
        assertThat(updatedFirmware.firmwareVersion()).isEqualTo("2.0");
        verify(deviceRepository, times(1)).findById(randomId);
        ArgumentCaptor<Device> captor = ArgumentCaptor.forClass(Device.class);
        verify(deviceRepository).save(captor.capture());
        Device saved = captor.getValue();
        assertThat(saved.getFirmwareVersion()).isEqualTo("2.0");
    }

    @Test
    void testUpdateFirmware_shouldThrowException_whenDeviceAlreadyHasSameFirmware() {
        //Given
        UUID randomId = UUID.randomUUID();
        Device device = new Device();
        device.setId(randomId);
        device.setFirmwareVersion("1.0");
        FirmwareUpdateDTO firmwareUpdateDTO = createFirmwareUpdateDTO(randomId, "1.0");
        when(deviceRepository.findById(randomId)).thenReturn(Optional.of(device));

        //When Then
        assertThatThrownBy(() -> deviceService.updateFirmware(firmwareUpdateDTO))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Device already has this firmware version");

        verify(deviceRepository, times(1)).findById(randomId);
    }

    @Test
    void testUpdateFirmware_shouldThrowException_whenNewFirmwareIsEmpty() {
        //Given
        UUID randomId = UUID.randomUUID();
        Device device = new Device();
        device.setId(randomId);
        device.setFirmwareVersion("1.0");
        FirmwareUpdateDTO firmwareUpdateDTO = createFirmwareUpdateDTO(randomId, "    ");
        when(deviceRepository.findById(randomId)).thenReturn(Optional.of(device));

        //When Then
        assertThatThrownBy(() -> deviceService.updateFirmware(firmwareUpdateDTO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Firmware version cannot be empty");

        verify(deviceRepository).findById(randomId);
    }

    @Test
    void testUpdateFirmware_shouldThrowException_whenInvalidStatus() {
        //Given
        UUID randomId = UUID.randomUUID();
        Device device = new Device();
        device.setId(randomId);
        device.setFirmwareVersion("1.0");
        device.setDeviceStatus(OFFLINE);
        FirmwareUpdateDTO firmwareUpdateDTO = createFirmwareUpdateDTO(
                randomId,
                "2.0"
        );
        when(deviceRepository.findById(randomId)).thenReturn(Optional.of(device));

        //When Then
        assertThatThrownBy(() -> deviceService.updateFirmware(firmwareUpdateDTO))
                .isInstanceOf(InvalidDeviceStatusException.class)
                .hasMessage("Firmware can only be updated if device is ACTIVE or in MAINTENANCE mode");
    }

    @Test
    void testUpdateFirmware_shouldThrowException_whenNotFoundDevice() {
        //Given
        UUID randomId = UUID.randomUUID();
        FirmwareUpdateDTO firmwareUpdateDTO = createFirmwareUpdateDTO(randomId,
                "2.0");
        when(deviceRepository.findById(randomId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.updateFirmware(firmwareUpdateDTO))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testUpdateDevice_shouldUpdateDevice_whenValid() {
        //Given
        UUID deviceId = UUID.randomUUID();
        UUID locationId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        DeviceUpdateDTO deviceUpdateDTO = createDefaultDeviceUpdateDTO(locationId, List.of(groupId), "Updated name");
        Device device = createDevice(deviceId, "Old name");
        Location location = createDefaultLocation(locationId);
        DeviceGroup deviceGroup = createDefaultDeviceGroup(groupId);
        Device savedDevice = createDevice(deviceId, "Updated name");
        savedDevice.setName("Updated name");
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                deviceId,
                "Updated name",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(locationRepository.findById(locationId)).thenReturn(Optional.of(location));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(deviceRepository.save(device)).thenReturn(savedDevice);
        when(deviceMapper.toResponseDto(savedDevice)).thenReturn(deviceResponseDTO);

        //When
        DeviceResponseDTO updatedDevice = deviceService.updateDevice(deviceId, deviceUpdateDTO);

        //Then
        assertThat(updatedDevice.id()).isEqualTo(deviceId);
        assertThat(updatedDevice.name()).isEqualTo("Updated name");

        verify(locationRepository).findById(locationId);
        verify(deviceGroupRepository).findById(groupId);
    }

    @Test
    void testUpdateDevice_shouldThrow_whenLocationNotFound() {
        //Given
        UUID locationId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        DeviceUpdateDTO deviceUpdateDTO = createDefaultDeviceUpdateDTO(locationId, List.of(), "name");
        Device device = new Device();
        device.setId(deviceId);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(locationRepository.findById(locationId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.updateDevice(deviceId, deviceUpdateDTO))
                .isInstanceOf(LocationNotFoundException.class)
                .hasMessage("Location not found");

        verify(deviceRepository).findById(deviceId);
        verify(locationRepository).findById(locationId);
    }

    @Test
    void testUpdateDevice_shouldThrow_whenDeviceGroupNotFound() {
        //Given
        UUID groupId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        DeviceUpdateDTO deviceUpdateDTO = createDefaultDeviceUpdateDTO(null, List.of(groupId), "name");
        Device device = new Device();
        device.setId(deviceId);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.updateDevice(deviceId, deviceUpdateDTO))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Group not found: " + groupId);

        verify(deviceGroupRepository).findById(groupId);
    }

    @Test
    void testUpdateDevice_shouldThrow_whenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUpdateDTO deviceUpdateDTO = new DeviceUpdateDTO(
                null,
                null,
                null,
                null,
                null,
                null,
                List.of()
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceService.updateDevice(deviceId, deviceUpdateDTO))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testUpdateStatus_shouldUpdate_whenValidTransitions() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceStatus(ACTIVE);
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                null,
                null,
                null,
                OFFLINE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        Device saved = new Device();
        saved.setDeviceStatus(OFFLINE);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceRepository.save(device)).thenReturn(saved);
        when(deviceMapper.toResponseDto(saved)).thenReturn(deviceResponseDTO);

        //When
        DeviceResponseDTO updatedStatus = deviceService.updateStatus(deviceId, OFFLINE);

        //Then
        assertThat(updatedStatus.deviceStatus()).isEqualTo(OFFLINE);
        ArgumentCaptor<Device> captor = ArgumentCaptor.forClass(Device.class);
        verify(deviceRepository).save(captor.capture());
        Device savedDevice = captor.getValue();
        assertThat(savedDevice.getDeviceStatus()).isEqualTo(OFFLINE);

        verify(deviceMapper).toResponseDto(saved);
    }

    @Test
    void testUpdateStatus_shouldThrowInvalidStatusException_whenInvalidTransaction() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceStatus(INACTIVE);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));

        //When Then
        assertThatThrownBy(() -> deviceService.updateStatus(deviceId, OFFLINE))
                .isInstanceOf(InvalidDeviceStatusException.class)
                .hasMessage("Invalid status transition: %s → %s", device.getDeviceStatus(), OFFLINE);
    }

    @Test
    void testUpdateStatus_shouldThrowInvalidStatusException_whenInactiveMaintenance() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        device.setDeviceStatus(INACTIVE);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));

        //When Then
        assertThatThrownBy(() -> deviceService.updateStatus(deviceId, MAINTENANCE))
                .isInstanceOf(InvalidDeviceStatusException.class)
                .hasMessage("Can not switch directly from inactive to maintenance status");
    }

    private DeviceCreateDTO createDefaultDeviceCreateDTO(UUID locationId, UUID... groupIds) {
        return new DeviceCreateDTO(
                "Lock",
                LOCK,
                "default manufacturer",
                ACTIVE,
                locationId,
                null,
                "192.168.0.3",
                "00:1A:2B:3C:4D:5E",
                null,
                groupIds == null ? List.of() : Arrays.asList(groupIds)
        );
    }

    private Location createDefaultLocation(UUID locationId) {
        Location location = new Location();
        location.setLocationId(locationId);
        return location;
    }

    private DeviceGroup createDefaultDeviceGroup(UUID groupId) {
        DeviceGroup group = new DeviceGroup();
        group.setId(groupId);
        return group;
    }

    private Device createDevice(UUID deviceId, String name) {
        Device device = new Device();
        device.setId(deviceId);
        device.setName(name);
        return device;
    }

    private FirmwareUpdateDTO createFirmwareUpdateDTO(UUID uuid, String newFirmware) {
        return new FirmwareUpdateDTO(
                uuid,
                newFirmware
        );
    }

    private DeviceUpdateDTO createDefaultDeviceUpdateDTO(UUID locationId, List<UUID> groupIds, String name) {
        return new DeviceUpdateDTO(
                name,
                "Light OOD",
                ACTIVE,
                locationId,
                "2.0",
                null,
                groupIds
        );
    }
}
