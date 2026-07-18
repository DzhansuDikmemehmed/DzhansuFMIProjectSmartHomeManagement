package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Detailed statistics about a specific device’s usage and performance over time.")
public record DeviceUsageStatisticsResponseDTO(
        @Schema(description = "Unique identifier of the device statistics record.",
                example = "550e8400-e29b-41d4-a716-446655440000")
        @NotNull
        UUID id,

        @Schema(description = "Name of the device associated with this statistics entry.",
                example = "Living Room Thermostat")

        String deviceName,

        @Schema(
                description = "Type of the device, e.g. LIGHT, CAMERA, LOCK, etc.",
                example = "THERMOSTAT"
        )
        DeviceType deviceType,

        @Schema(description = "Timestamp when the data was recorded.",
                example = "2025-10-24T15:45:00")
        LocalDateTime timestamp,

        @Schema(description = "Amount of energy consumed during the operation period, measured in kilowatt-hours (kWh).",
                example = "3.75")
        Double energyConsumption,

        @Schema(description = "Type of operation the device performed during the recorded period.",
                example = "ON")
        OperationType operationType,

        @Schema(description = "Total runtime duration of the device during the operation period.",
                example = "1.0")
        Duration runtime) {
}
