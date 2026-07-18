package org.fmi.SmartHomeDeviceManagementSystem.services;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.*;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Location;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceGroupRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.LocationRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.FirmwareUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.*;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Service class responsible for managing devices in the Smart Home Device Management System.
 * <p>
 * This service handles operations such as creating, updating, deleting devices,
 * updating device status and firmware, and validating uniqueness of MAC and IP addresses.
 * It also manages device associations with locations and device groups.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;

    private final LocationRepository locationRepository;

    private final DeviceGroupRepository deviceGroupRepository;

    private final DeviceMapper deviceMapper;

    private static final Map<DeviceStatus, Set<DeviceStatus>> VALID_TRANSITIONS = Map.of(
            INACTIVE, Set.of(ACTIVE, INACTIVE),
            ACTIVE, Set.of(OFFLINE, MAINTENANCE, INACTIVE, ACTIVE),
            OFFLINE, Set.of(ONLINE, OFFLINE),
            ONLINE, Set.of(OFFLINE, ACTIVE, ONLINE),
            MAINTENANCE, Set.of(ACTIVE, MAINTENANCE)
    );

    public DeviceResponseDTO createDevice(DeviceCreateDTO deviceCreateDTO) {
        isValidDeviceDTO(deviceCreateDTO);
        Device mappedDevice = deviceMapper.toDevice(deviceCreateDTO);
        UUID locationId = deviceCreateDTO.locationId();
        if (locationId != null) {
            Location location = locationRepository.findById(locationId)
                    .orElseThrow(() -> new LocationNotFoundException("Location not found for ID: " + locationId));
            mappedDevice.setLocation(location);
        }
        if (deviceCreateDTO.groupIds() != null && !deviceCreateDTO.groupIds().isEmpty()) {
            List<DeviceGroup> deviceGroups = deviceCreateDTO.groupIds()
                    .stream()
                    .map(id -> deviceGroupRepository.findById(id)
                            .orElseThrow(() -> new DeviceGroupNotFoundException("Group not found.")))
                    .toList();
            mappedDevice.setDeviceGroups(deviceGroups);
            for (DeviceGroup group : deviceGroups) {
                group.getDevices().add(mappedDevice);
            }
        }
        Device saved = deviceRepository.save(mappedDevice);
        return deviceMapper.toResponseDto(saved);
    }

    public List<DeviceResponseDTO> getAllDevices() {
        return deviceRepository.findAll()
                .stream()
                .map(deviceMapper::toResponseDto)
                .toList();
    }

    public DeviceResponseDTO getDeviceById(UUID id) {
        return deviceMapper.toResponseDto(deviceRepository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found.")));
    }

    public List<DeviceResponseDTO> getAllDevicesFiltered(DeviceStatus deviceStatus,
                                                         DeviceType deviceType) {
        List<Device> devices;
        if (deviceType != null && deviceStatus != null) {
            devices = deviceRepository.findByDeviceStatusAndDeviceType(deviceStatus, deviceType);
        } else if (deviceType != null) {
            devices = deviceRepository.findByDeviceType(deviceType);
        } else if (deviceStatus != null) {
            devices = deviceRepository.findByDeviceStatus(deviceStatus);
        } else {
            return getAllDevices();
        }
        return devices
                .stream()
                .map(deviceMapper::toResponseDto)
                .toList();
    }

    @Transactional
    public DeviceResponseDTO updateDevice(UUID id, DeviceUpdateDTO deviceUpdateDTO) {
        Device device = deviceRepository.findById(id).
                orElseThrow(() -> new DeviceNotFoundException("Device not found"));
        deviceMapper.updateDeviceFromDto(deviceUpdateDTO, device);
        validateLocation(deviceUpdateDTO, device);
        validateDeviceGroups(deviceUpdateDTO, device);
        Device saved = deviceRepository.save(device);
        return deviceMapper.toResponseDto(saved);
    }

    public void deleteDevice(UUID deviceId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException(
                        "Cannot delete. Device not found with ID: " + deviceId));
        List<DeviceGroup> groupsContainingDevice = deviceGroupRepository.findByDevicesContaining(device);
        for (DeviceGroup group : groupsContainingDevice) {
            group.getDevices().remove(device);
        }
        deviceGroupRepository.saveAll(groupsContainingDevice);
        deviceRepository.delete(device);
    }

    public DeviceResponseDTO updateStatus(UUID deviceId, DeviceStatus deviceStatus) {
        Device foundDevice = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found."));
        validateDeviceStatus(foundDevice.getDeviceStatus(), deviceStatus);
        foundDevice.setDeviceStatus(deviceStatus);
        Device saved = deviceRepository.save(foundDevice);
        return deviceMapper.toResponseDto(saved);
    }

    public DeviceResponseDTO updateFirmware(FirmwareUpdateDTO firmwareUpdateDTO) {
        Device device = deviceRepository.findById(firmwareUpdateDTO.id()).orElseThrow(
                () -> new DeviceNotFoundException("Device not found")
        );
        validateNewFirmware(device, firmwareUpdateDTO.newFirmware());
        device.setFirmwareVersion(firmwareUpdateDTO.newFirmware());
        device.setLastActivity(LocalDateTime.now());
        Device saved = deviceRepository.save(device);
        return deviceMapper.toResponseDto(saved);
    }

    private void validateNewFirmware(Device device, String newFirmware) {
        if (newFirmware == null || newFirmware.isBlank()) {
            throw new IllegalArgumentException("Firmware version cannot be empty");
        }
        if (newFirmware.equals(device.getFirmwareVersion())) {
            throw new IllegalStateException("Device already has this firmware version");
        }
        if (!device.getDeviceStatus().equals(MAINTENANCE) && !device.getDeviceStatus().equals(ACTIVE)) {
            throw new InvalidDeviceStatusException("Firmware can only be updated if device is ACTIVE or in MAINTENANCE mode");
        }
    }

    private void isValidDeviceDTO(DeviceCreateDTO deviceCreateDTO) {
        if (deviceCreateDTO.macAddress() != null &&
                !isMacAddressUnique(deviceCreateDTO.macAddress())) {
            throw new DuplicateDeviceException("Device with this MAC address already exists.");
        }
        if (deviceCreateDTO.ipAddress() != null &&
                !isIpAddressUnique(deviceCreateDTO.ipAddress())) {
            throw new DuplicateDeviceException("Device with this IP address already exists.");
        }
    }

    private boolean isMacAddressUnique(String macAddress) {
        return deviceRepository.findByMacAddress(macAddress).isEmpty();
    }

    private boolean isIpAddressUnique(String ipAddress) {
        return deviceRepository.findByIpAddress(ipAddress).isEmpty();
    }

    private void validateDeviceGroups(DeviceUpdateDTO deviceUpdateDTO, Device device) {
        List<UUID> newIds = deviceUpdateDTO.groupIds() == null
                ? List.of()
                : deviceUpdateDTO.groupIds();
        for (DeviceGroup group : new ArrayList<>(device.getDeviceGroups())) {
            if (!newIds.contains(group.getId())) {
                group.getDevices().remove(device);
                device.getDeviceGroups().remove(group);
            }
        }
        for (UUID id : newIds) {
            DeviceGroup group = deviceGroupRepository.findById(id)
                    .orElseThrow(() -> new DeviceGroupNotFoundException("Group not found: " + id));

            if (!device.getDeviceGroups().contains(group)) {
                device.getDeviceGroups().add(group);
                group.getDevices().add(device);
            }
        }
    }

    private void validateLocation(DeviceUpdateDTO deviceUpdateDTO, Device device) {
        if (deviceUpdateDTO.locationId() != null) {
            Location location = locationRepository.findById(deviceUpdateDTO.locationId())
                    .orElseThrow(() -> new LocationNotFoundException("Location not found"));
            device.setLocation(location);
        }
    }

    private void validateDeviceStatus(DeviceStatus current, DeviceStatus newStatus) {
        if (VALID_TRANSITIONS.getOrDefault(current, Set.of()).contains(newStatus)) {
            return;
        }
        if (current == INACTIVE && newStatus == MAINTENANCE) {
            throw new InvalidDeviceStatusException("Can not switch directly from inactive to maintenance status");
        }
        throw new InvalidDeviceStatusException(String.format(
                "Invalid status transition: %s → %s", current, newStatus));
    }
}
