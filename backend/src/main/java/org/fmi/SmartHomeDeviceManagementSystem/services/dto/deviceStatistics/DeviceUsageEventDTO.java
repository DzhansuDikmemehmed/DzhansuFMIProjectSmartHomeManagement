package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "DTO for recording a usage event of a device.")
public record DeviceUsageEventDTO(
        @Schema(description = "Unique identifier of the device.",
                example = "550e8400-e29b-41d4-a716-446655440000")
        UUID deviceId,

        @Schema(description = "Timestamp when the data was recorded.",
                example = "2025-10-24T15:45:00")
        LocalDateTime timestamp,

        @Schema(description = "Type of operation the device performed during the recorded period.",
                example = "ON")
        OperationType operationType,

        @Schema(description = "Amount of energy consumed during the operation period, measured in kilowatt-hours (kWh).",
                example = "3.75")
        Double energyConsumption,

        @Schema(description = "Total runtime duration of the device during the operation period.",
                example = "1.0")
        Duration runtime
) {
}
