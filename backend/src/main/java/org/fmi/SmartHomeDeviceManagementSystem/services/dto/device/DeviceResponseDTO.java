package org.fmi.SmartHomeDeviceManagementSystem.services.dto.device;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Schema(description = "Information about a device managed in the Smart Home system.")
public record DeviceResponseDTO(
        @Schema(
                description = "Unique identifier of the device.",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        @NotNull
        UUID id,

        @Schema(
                description = "Human-readable name of the device.",
                example = "Living Room Temperature Sensor"
        )
        String name,

        @Schema(
                description = "Type of the device, e.g. LOCK, CAMERA, LIGHT, etc.",
                example = "LOCK"
        )
        DeviceType deviceType,

        @Schema(
                description = "Current operational status of the device.",
                example = "ACTIVE"
        )
        DeviceStatus deviceStatus,

        @Schema(
                description = "Manufacturer or brand of the device.",
                example = "Philips"
        )
        String manufacturer,

        @Schema(
                description = "Firmware version currently installed on the device.",
                example = "v1.0.3"
        )
        String firmwareVersion,

        @Schema(
                description = "Date when the device was installed in the system.",
                example = "2025-10-15"
        )
        LocalDate installationDate,

        @Schema(
                description = "IPv4 address of the device.",
                example = "192.168.1.15"
        )
        String ipAddress,

        @Schema(
                description = "MAC address of the device’s network interface.",
                example = "00:1A:2B:3C:4D:5E"
        )
        String macAddress,

        @Schema(
                description = "Name of the location where the device is installed.",
                example = "Living Room"
        )
        String locationName,

        @Schema(
                description = "List of group names this device belongs to.",
                example = "[\"Temperature Sensors\", \"Living Room Devices\"]"
        )
        List<String> groupNames,

        @Schema(description = "ID of the location where the device is installed.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID locationId,
        @Schema(description = "List of group IDs this device belongs to.", example = "[\"a1b2c3d4-5678-90ab-cdef-1234567890ab\"]")
        List<UUID> groupIds) {

    public DeviceResponseDTO {
        if (groupNames == null) {
            groupNames = List.of();
        }
        if(groupIds == null){
                groupIds = List.of();
        }
    }
}
