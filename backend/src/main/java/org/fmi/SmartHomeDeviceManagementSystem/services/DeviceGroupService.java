package org.fmi.SmartHomeDeviceManagementSystem.services;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.ACTIVE;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.INACTIVE;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Location;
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
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceGroupService {

    private final DeviceGroupRepository deviceGroupRepository;

    private final LocationRepository locationRepository;

    private final DeviceRepository deviceRepository;

    private final DeviceUsageStatisticsRepository deviceUsageStatisticsRepository;

    private final DeviceGroupMapper deviceGroupMapper;

    private final DeviceMapper deviceMapper;

    private final DeviceService deviceService;

    @Transactional
    public DeviceGroupResponseDTO createDeviceGroup(DeviceGroupCreateDTO deviceGroupCreateDTO) {
        isValidDeviceGroup(deviceGroupCreateDTO);
        DeviceGroup mapperDeviceGroup = deviceGroupMapper.toDeviceGroup(deviceGroupCreateDTO);
        UUID locationId = deviceGroupCreateDTO.locationId();
        assignLocationIfExists(locationId, mapperDeviceGroup);
        assignDevicesIfPresent(deviceGroupCreateDTO, mapperDeviceGroup);
        DeviceGroup saved = deviceGroupRepository.save(mapperDeviceGroup);
        return deviceGroupMapper.toDeviceGroupResponse(saved);
    }

    @Transactional
    public DeviceGroupResponseDTO updateDeviceGroup(UUID uuid, DeviceGroupUpdateDTO deviceGroupUpdateDTO) {
        DeviceGroup deviceGroup = deviceGroupRepository.findById(uuid)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found"));
        assignLocationIfExists(deviceGroupUpdateDTO.locationId(), deviceGroup);
        if (deviceGroupUpdateDTO.deviceIds() != null && !deviceGroupUpdateDTO.deviceIds().isEmpty()) {
            assignDevicesToGroup(deviceGroup, deviceGroupUpdateDTO.deviceIds());
        }
        deviceGroupMapper.toDeviceGroupUpdateDTO(deviceGroupUpdateDTO, deviceGroup);
        DeviceGroup savedDeviceGroup = deviceGroupRepository.save(deviceGroup);
        return deviceGroupMapper.toDeviceGroupResponse(savedDeviceGroup);
    }

    @Transactional
    public void deleteDeviceGroup(UUID groupId) {
        DeviceGroup deviceGroup = deviceGroupRepository.findById(groupId)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found"));
        deviceGroup.getDevices().forEach(device -> device.getDeviceGroups().remove(deviceGroup));
        deviceRepository.saveAll(deviceGroup.getDevices());
        deviceGroupRepository.deleteById(groupId);
    }

    @Transactional
    public void deleteDeviceFromGroup(UUID groupId, UUID deviceId) {
        DeviceGroup deviceGroup = deviceGroupRepository.findById(groupId)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found"));
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));
        if (!deviceGroup.getDevices().contains(device)) {
            throw new DeviceNotFoundException("Device is not part of this group");
        }
        deviceGroup.getDevices().remove(device);
        device.getDeviceGroups().remove(deviceGroup);
        deviceRepository.save(device);
        deviceGroupRepository.save(deviceGroup);
    }

    public List<DeviceGroupResponseDTO> getAllDeviceGroups() {
        return deviceGroupRepository.findAll()
                .stream()
                .map(deviceGroupMapper::toDeviceGroupResponse)
                .toList();
    }

    public DeviceGroupResponseDTO getDeviceGroupById(UUID uuid) {
        return deviceGroupMapper.toDeviceGroupResponse(deviceGroupRepository.findById(uuid)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found")));
    }

    @Transactional(rollbackFor = Exception.class)
    public void activateAllDevices(UUID groupId) {
        DeviceGroup deviceGroup = deviceGroupRepository.findById(groupId)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found."));
        deviceGroup.getDevices().forEach(device -> {
            deviceService.updateStatus(device.getId(), ACTIVE);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void deactivateAllDevices(UUID groupId) {
        DeviceGroup deviceGroup = deviceGroupRepository.findById(groupId)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found"));
        deviceGroup.getDevices().forEach(device -> {
            deviceService.updateStatus(device.getId(), INACTIVE);
        });
    }

    @Transactional
    public DeviceGroupResponseDTO addDevicesToGroup(UUID groupId, List<UUID> deviceIds) {
        DeviceGroup deviceGroup = deviceGroupRepository.findById(groupId)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found"));
        if (deviceIds == null || deviceIds.isEmpty()) {
            throw new InvalidDeviceListException("Device ID list cannot be empty");
        }
        assignDevicesToGroup(deviceGroup, deviceIds);
        DeviceGroup save = deviceGroupRepository.save(deviceGroup);
        return deviceGroupMapper.toDeviceGroupResponse(save);
    }

    @Transactional(readOnly = true)
    public List<DeviceResponseDTO> getDevicesByGroupName(String name) {
        List<Device> devicesByGroupName = deviceGroupRepository.findDevicesByGroupName(name);
//        if (devicesByGroupName.isEmpty()) {
//            throw new DeviceGroupNotFoundException("No devices found for group name: " + name);
//        }
        return devicesByGroupName
                .stream()
                .map(deviceMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupStatisticsDTO calculateGroupStatistics(UUID groupId) {
        DeviceGroup deviceGroup = deviceGroupRepository.findById(groupId)
                .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found"));
        List<Device> devices = deviceGroup.getDevices();
        int totalDevices = devices.size();
        long activeDevices = devices
                .stream()
                .filter(d -> d.getDeviceStatus() == ACTIVE)
                .count();
        List<DeviceStatistics> statistics = deviceUsageStatisticsRepository.findAllByDeviceIn(devices);
        double totalEnergyConsumption = statistics
                .stream()
                .mapToDouble(stat ->
                        stat.getEnergyConsumption() != null ? stat.getEnergyConsumption() : 0.0
                ).sum();
        double angRuntimeInMinutes = statistics
                .stream()
                .map(DeviceStatistics::getRuntime)
                .filter(Objects::nonNull)
                .mapToDouble(Duration::toMinutes)
                .average()
                .orElse(0.0);
        return new GroupStatisticsDTO(
                deviceGroup.getId(),
                deviceGroup.getName(),
                totalDevices,
                activeDevices,
                totalEnergyConsumption,
                angRuntimeInMinutes
        );
    }

    private void assignDevicesIfPresent(DeviceGroupCreateDTO deviceGroupCreateDTO, DeviceGroup mapperDeviceGroup) {
        if (deviceGroupCreateDTO.deviceIds() != null && !deviceGroupCreateDTO.deviceIds().isEmpty()) {
            assignDevicesToGroup(mapperDeviceGroup, deviceGroupCreateDTO.deviceIds());
        }
    }

    private void assignLocationIfExists(UUID locationId, DeviceGroup mapperDeviceGroup) {
        if (locationId != null) {
            Location location = locationRepository.findById(locationId)
                    .orElseThrow(() -> new LocationNotFoundException("Location not found with ID:" + locationId));
            mapperDeviceGroup.setLocation(location);
        }
    }

    private void isValidDeviceGroup(DeviceGroupCreateDTO deviceGroupCreateDTO) {
        if (deviceGroupCreateDTO.name() != null &&
                !isDeviceGroupNameUnique(deviceGroupCreateDTO.name())) {
            throw new DuplicateDeviceGroupException("Device Group with name '" + deviceGroupCreateDTO.name() + "' already exists.");
        }
    }

    private boolean isDeviceGroupNameUnique(String name) {
        return deviceGroupRepository.findByName(name).isEmpty();
    }

    private void assignDevicesToGroup(DeviceGroup deviceGroup, List<UUID> deviceIds) {
        List<Device> devices = deviceIds
                .stream()
                .map(id -> deviceRepository.findById(id)
                        .orElseThrow(() -> new DeviceNotFoundException("Device not found")))
                .toList();
        for (Device device : devices) {
            if (!deviceGroup.getDevices().contains(device)) {
                deviceGroup.getDevices().add(device);
            }
            if (device.getDeviceGroups() != null && !device.getDeviceGroups().contains(deviceGroup)) {
                device.getDeviceGroups().add(deviceGroup);
            }
        }
    }
}
