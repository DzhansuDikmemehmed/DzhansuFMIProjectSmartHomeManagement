package org.fmi.SmartHomeDeviceManagementSystem.services.dto.device;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidIpAddress;
import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidMacAddress;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Schema(description = "DTO used for registering a new smart home device in the system.")
public record DeviceCreateDTO(

        @Schema(
                description = "Human-readable name of the device.",
                example = "Living Room Temperature Sensor"
        )
        @NotBlank(message = "Device name is required")
        String name,

        @Schema(
                description = "Type of the device, e.g. SENSOR, LOCK, LIGHT, etc.",
                example = "LOCK"
        )
        @NotNull(message = "Device type is required")
        DeviceType deviceType,

        @Schema(
                description = "Manufacturer or brand of the device.",
                example = "Philips"
        )
        @NotBlank(message = "Manufacturer is required")
        String manufacturer,

        @Schema(
                description = "Initial operational status of the device.",
                example = "ACTIVE"
        )
        @NotNull(message = "Device status is required")
        DeviceStatus deviceStatus,

        @Schema(
                description = "Identifier of the location where the device will be installed. Optional field.",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
        )
        UUID locationId,

        @Schema(
                description = "Current firmware version installed on the device. Optional field.",
                example = "v1.0.3"
        )
        String firmwareVersion,

        @Schema(
                description = "IPv4 address assigned to the device.",
                example = "192.168.1.15"
        )
        @NotBlank(message = "Ip address is required")
        @ValidIpAddress
        String ipAddress,

        @Schema(
                description = "MAC address of the device network interface.",
                example = "00:1A:2B:3C:4D:5E"
        )
        @NotBlank(message = "Mac address is required")
        @ValidMacAddress
        String macAddress,

        @Schema(
                description = "Date when the device was physically installed. Optional field.",
                example = "2025-10-15"
        )
        LocalDate installationDate,

        @Schema(
                description = "List of group identifiers that the device belongs to. Can be empty.",
                example = "[\"a1b2c3d4-5678-90ab-cdef-1234567890ab\", \"22345678-9abc-def0-1234-567890abcdef\"]"
        )
        List<UUID> groupIds
) {
       public DeviceCreateDTO{
               if (groupIds == null) {
                       groupIds = new ArrayList<>();
               }
        }
}
