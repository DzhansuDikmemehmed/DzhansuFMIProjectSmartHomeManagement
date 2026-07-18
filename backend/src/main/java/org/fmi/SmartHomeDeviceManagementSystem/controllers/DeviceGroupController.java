package org.fmi.SmartHomeDeviceManagementSystem.controllers;

import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.services.DeviceGroupService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.GroupStatisticsDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing {@link DeviceGroup} entities.
 * <p>
 * Provides endpoints to create, update, delete, and retrieve device groups,
 * as well as manage devices within groups and perform related operations
 * such as activation/deactivation and statistics calculation.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/device-groups")
@Tag(name = "Device group")
@SecurityRequirement(name = "bearerAuth")
public class DeviceGroupController {

    private final DeviceGroupService deviceGroupService;

    @Operation(
            summary = "Create a new device group",
            description = "Registers a new device group with optional devices and location assignment.",
            responses = {
                    @ApiResponse(
                            description = "Device group successfully created",
                            responseCode = "201"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request body or duplicate group name"
                    )
            }
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public DeviceGroupResponseDTO registerDeviceGroup(@Valid @RequestBody DeviceGroupCreateDTO deviceGroupCreateDTO) {
        return deviceGroupService.createDeviceGroup(deviceGroupCreateDTO);
    }

    @Operation(
            summary = "Get a device group by ID",
            description = "Fetches detailed information about a specific device group by its UUID.",
            responses = {
                    @ApiResponse(
                            description = "Device group retrieved successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Device group not found"
                    )
            }
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER')")
    public DeviceGroupResponseDTO getDeviceGroupById(@PathVariable UUID id) {
        return deviceGroupService.getDeviceGroupById(id);
    }

    @Operation(
            summary = "Update an existing device group",
            description = "Modifies an existing device group's information, such as its name, location, or devices.",
            responses = {
                    @ApiResponse(
                            description = "Device group updated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Device group or location not found"
                    )
            }
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public DeviceGroupResponseDTO updateDeviceGroup(@PathVariable UUID id,
                                                    @Valid @RequestBody DeviceGroupUpdateDTO deviceGroupUpdateDTO) {
        return deviceGroupService.updateDeviceGroup(id, deviceGroupUpdateDTO);
    }

    @Operation(
            summary = "Delete a device group",
            description = "Deletes a device group by ID and removes its relationships with assigned devices.",
            responses = {
                    @ApiResponse(
                            description = "Device group deleted successfully",
                            responseCode = "204"
                    ),
                    @ApiResponse(
                            description = "Device group not found",
                            responseCode = "404"
                    )
            }
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void deleteDeviceGroup(@PathVariable UUID id) {
        deviceGroupService.deleteDeviceGroup(id);
    }

    @Operation(
            summary = "Add devices to a group",
            description = "Assigns one or more devices to a specific device group.",
            responses = {
                    @ApiResponse(
                            description = "Devices successfully added to group",
                            responseCode = "200"
                    ),
                    @ApiResponse(responseCode = "404",
                            description = "Device or group not found")
            }
    )
    @PostMapping("/{groupId}/devices")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public DeviceGroupResponseDTO addDevicesToGroup(@PathVariable UUID groupId,
                                                    @RequestBody List<UUID> deviceIds) {
        return deviceGroupService.addDevicesToGroup(groupId, deviceIds);
    }

    @Operation(
            summary = "Remove a device from a group",
            description = "Removes a specific device from a given device group.",
            responses = {
                    @ApiResponse(
                            description = "Device removed from group successfully",
                            responseCode = "204"
                    ),
                    @ApiResponse(
                            description = "Device or group not found",
                            responseCode = "404"
                    )
            }
    )
    @DeleteMapping("/{id}/devices/{deviceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void deleteDevicesFromGroup(@PathVariable UUID id,
                                       @PathVariable UUID deviceId) {
        deviceGroupService.deleteDeviceFromGroup(id, deviceId);
    }

    @Operation(
            summary = "Activate all devices in a group",
            description = "Sets the status of all devices in the specified group to ACTIVE.",
            responses = {
                    @ApiResponse(
                            description = "All devices activated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(responseCode = "404", description = "Device group not found")
            }
    )
    @PatchMapping("/{id}/activate-all")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void activateAllDevicesInGroup(@PathVariable UUID id) {
        deviceGroupService.activateAllDevices(id);
    }

    @Operation(
            summary = "Deactivate all devices in a group",
            description = "Sets the status of all devices in the specified group to INACTIVE.",
            responses = {
                    @ApiResponse(
                            description = "All devices deactivated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(responseCode = "404", description = "Device group not found")
            }
    )
    @PatchMapping("/{id}/deactivate-all")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void deactivateAllDevicesInGroup(@PathVariable UUID id) {
        deviceGroupService.deactivateAllDevices(id);
    }

    @Operation(
            summary = "Get group statistics",
            description = "Calculates energy consumption, runtime, and active device count for a given group.",
            responses = {
                    @ApiResponse(
                            description = "Group statistics retrieved successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(responseCode = "404", description = "Device group not found")
            }
    )
    @GetMapping("{id}/statistics")
    @PreAuthorize("hasAnyRole('USER')")
    public GroupStatisticsDTO calculateGroupStatistics(@PathVariable UUID id) {
        return deviceGroupService.calculateGroupStatistics(id);
    }

    @Operation(
            summary = "Get all device groups",
            description = "Retrieves a list of all registered device groups, including their details.",
            responses = {
                    @ApiResponse(
                            description = "List of all device groups",
                            responseCode = "200"
                    )
            }
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('USER')")
    public List<DeviceGroupResponseDTO> getAllDeviceGroups() {
        return deviceGroupService.getAllDeviceGroups();
    }

    @Operation(
            summary = "Find devices by group name",
            description = "Retrieves all devices that belong to a device group with the specified name.",
            responses = {
                    @ApiResponse(
                            description = "Devices retrieved successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(responseCode = "404", description = "No devices found for the specified group name")
            }
    )
    @GetMapping("/by-name")
    @PreAuthorize("hasAnyRole('USER')")
    public List<DeviceResponseDTO> getGroupsDeviceByGroupName(@RequestParam String groupName) {
        return deviceGroupService.getDevicesByGroupName(groupName);
    }
}
