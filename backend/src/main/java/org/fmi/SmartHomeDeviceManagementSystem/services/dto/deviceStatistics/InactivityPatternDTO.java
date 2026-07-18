package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Represents inactivity statistics and patterns for a specific device.")
public record InactivityPatternDTO(
        @Schema(description = "Unique identifier of the device being analyzed.",
        example = "550e8400-e29b-41d4-a716-446655440000")
        UUID deviceId,

        @Schema(description = "Name of the device being analyzed.",
                example = "Led Lamp")
        String deviceName,

        @Schema(description = "Type of the device, e.g. LIGHT, CAMERA, LOCK, etc.",
                example = "LAMP")
        DeviceType deviceType,

        @Schema(description = "Date of the last recorded activity for the device.",
        example = "2025-10-10")
        LocalDate lastActiveDay,

        @Schema(description = "Number of days the device has been inactive since its last activity.",
                example = "12")
        long daysInactive,

        @Schema(description = "Indicates the operational state of a device for monitoring and statistics.",
                example = "ON")
        OperationType operationType
        ) {
}
