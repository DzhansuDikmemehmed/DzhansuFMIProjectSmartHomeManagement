package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Represents a comparative energy consumption report for a device over two periods.")
public record ComparativeEnergyReportDTO(
        @Schema(description = "Unique identifier of the device for which the report is generated.",
        example = "550e8400-e29b-41d4-a716-446655440000")
        UUID deviceId,

        @Schema(description = "Name of the device.",
                example = "Living room thermostat")
        String deviceName,

        @Schema(description = "Total energy consumed by the device during the current period (in kWh).",
                example = "125.5")
        double currentPeriodTotal,

        @Schema(description = "Total energy consumed by the device during the previous period (in kWh).",
                example = "100.5")
        double previousPeriodTotal,

        @Schema(description = "Absolute difference in energy consumption between the current and previous periods (in kWh).",
                example = "25.0")
        double difference,

        @Schema(description = "Percentage change in energy consumption between the current and previous periods.",
                example = "25.5%")
        double percentage
) {
}
