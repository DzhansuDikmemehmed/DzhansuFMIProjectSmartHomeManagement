package org.fmi.SmartHomeDeviceManagementSystem.controllers;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.ACTIVE;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.INACTIVE;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.services.DeviceService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.FirmwareUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.FirmwareNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller responsible for managing smart home devices.
 *
 * <p>Provides endpoints to create, update, delete, retrieve, and manage the status and firmware of devices.
 * Supports filtering by device status and type, as well as activating and deactivating devices.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/devices")
@Tag(name = "Device")
@SecurityRequirement(name = "bearerAuth")
public class DeviceController {

    private final DeviceService deviceService;

    @Operation(
            summary = "Register a new device",
            description = "Creates and registers a new device in the system based on the provided data. "
                    + "Requires valid device information such as name, type, and serial number.",
            responses = {
                    @ApiResponse(
                            description = "Device successfully created",
                            responseCode = "201"
                    )
            }
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public DeviceResponseDTO registerDevice(@Valid @RequestBody DeviceCreateDTO deviceCreateDTO) {
        return deviceService.createDevice(deviceCreateDTO);
    }

    @Operation(
            summary = "Get all registered devices",
            description = "Returns a list of all devices in the system. "
                    + "Optionally, you can filter the results by device status and/or device type "
                    + "using query parameters: 'deviceStatus' and 'deviceType'.",
            responses = {
                    @ApiResponse(
                            description = "List of devices successfully retrieved",
                            responseCode = "200"
                    )
            }
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('USER')")
    public List<DeviceResponseDTO> allDevices(@RequestParam(required = false) DeviceStatus deviceStatus,
                                                              @RequestParam(required = false) DeviceType deviceType) {
        return deviceService.getAllDevicesFiltered(deviceStatus, deviceType);
    }

    @Operation(
            summary = "Get device by ID",
            description = "Retrieves detailed information about a specific device, identified by its unique ID.",
            responses = {
                    @ApiResponse(
                            description = "Device found and returned successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device with the given ID not found",
                            responseCode = "404"
                    )
            }
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER')")
    public DeviceResponseDTO getDeviceById(@PathVariable UUID id) {
        return deviceService.getDeviceById(id);
    }

    @Operation(
            summary = "Update existing device",
            description = "Updates the information of an existing device identified by its unique ID. "
                    + "Requires a valid request body containing the updated device details.",
            responses = {
                    @ApiResponse(
                            description = "Device successfully updated",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device with the given ID not found",
                            responseCode = "404"
                    )
            }
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public DeviceResponseDTO updateDevice(@PathVariable UUID id,
                                                          @Valid @RequestBody DeviceUpdateDTO deviceUpdateDTO) {
        return deviceService.updateDevice(id, deviceUpdateDTO);
    }

    @Operation(
            summary = "Delete device by ID",
            description = "Deletes an existing device from the system, identified by its unique ID. "
                    + "If the device does not exist, a 404 response will be returned.",
            responses = {
                    @ApiResponse(
                            description = "Device successfully deleted",
                            responseCode = "204"
                    ),
                    @ApiResponse(
                            description = "Device with the given ID not found",
                            responseCode = "404"
                    )
            }
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void deleteDevice(@PathVariable UUID id) {
        deviceService.deleteDevice(id);
    }

    @Operation(
            description = "Partially updates the status of an existing device identified by its unique ID. "
                    + "The new status is provided as a query parameter.",
            summary = "Update device status",
            responses = {
                    @ApiResponse(
                            description = "Device status successfully updated",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public DeviceResponseDTO updateStatus(@PathVariable UUID id,
                                                            @RequestParam DeviceStatus deviceStatus){
        return deviceService.updateStatus(id, deviceStatus);
    }

    /**
     * Activates the device with the given ID.
     * <p>
     * This endpoint is functionally equivalent to calling:
     * {@code PATCH /api/devices/{id}/status?deviceStatus=ACTIVE}.
     * </p>
     * <p>
     * It exists to comply with the API requirements specified in the project
     * (ticket), which explicitly require separate endpoints for activating
     * and deactivating devices. Having a dedicated endpoint improves API
     * readability and makes the intent more explicit for clients.
     * </p>
     *
     * @param id the ID of the device to activate
     * @return the updated device as a {@link DeviceResponseDTO}
     */
    @Operation(
            description = "Activates the device identified by its unique ID. "
                    + "This endpoint is functionally equivalent to calling "
                    + "`PATCH /api/devices/{id}/status?deviceStatus=ACTIVE`, "
                    + "but exists as a dedicated endpoint for improved readability "
                    + "and compliance with project requirements.",
            summary = "Activate a device",
            responses = {
                    @ApiResponse(
                            description = "Device successfully activated",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device with the given ID not found.",
                            responseCode = "404"
                    )
            }
    )
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public  DeviceResponseDTO activateDevice(@PathVariable UUID id){
        return deviceService.updateStatus(id, ACTIVE);
    }

    /**
     * Deactivates the device with the given ID.
     * <p>
     * This endpoint is functionally equivalent to calling:
     * {@code PATCH /api/devices/{id}/status?deviceStatus=INACTIVE}.
     * </p>
     * <p>
     * It exists to comply with the API requirements specified in the project
     * (ticket), which explicitly require separate endpoints for activating
     * and deactivating devices. Having a dedicated endpoint improves API
     * readability and makes the intent more explicit for clients.
     * </p>
     *
     * @param id the ID of the device to deactivate
     * @return the updated device as a {@link DeviceResponseDTO}
     */
    @Operation(
            description = "Deactivates the device identified by its unique ID. "
                    + "This endpoint is functionally equivalent to calling "
                    + "`PATCH /api/devices/{id}/status?deviceStatus=INACTIVE`, "
                    + "but exists as a dedicated endpoint for improved readability "
                    + "and compliance with project requirements.",
            summary = "Deactivate device",
            responses = {
                    @ApiResponse(
                            description = "Device successfully deactivated.",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device with the given ID not found.",
                            responseCode = "404"
                    )
            }
    )
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public DeviceResponseDTO deactivateDevice(@PathVariable UUID id){
        return deviceService.updateStatus(id, INACTIVE);
    }

    @Operation(
            description = "Updates the firmware version of a specific device identified by its unique ID. "
                    + "The request body must include the device ID and the new firmware details. "
                    + "If the ID in the path does not match the ID in the request body, a 404 error is returned.",
            summary = "Update device firmware.",
            responses = {
                    @ApiResponse(
                            description = "Firmware successfully updated",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device or firmware not found",
                            responseCode = "404"
                    )
            }
    )
    @PatchMapping("/{id}/update-firmware")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public DeviceResponseDTO updateFirmware(@PathVariable UUID id,
                                                            @Valid @RequestBody FirmwareUpdateDTO firmwareUpdateDTO){
       if (!id.equals(firmwareUpdateDTO.id())){
           throw new FirmwareNotFoundException("Not found.");
       }
        return deviceService.updateFirmware(firmwareUpdateDTO);
    }
}
