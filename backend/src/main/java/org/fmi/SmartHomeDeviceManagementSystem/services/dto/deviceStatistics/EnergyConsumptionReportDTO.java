package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Represents an aggregated report of energy consumption for a device or group of devices.")
public record EnergyConsumptionReportDTO(

        @Schema(description = "Unique identifier of the device or group for which the report is generated.",
        example = "550e8400-e29b-41d4-a716-446655440000")
        UUID targetId,

        @Schema(description = "Name of the device or group.",
        example = "Living Room devices")
        String targetName,

        @Schema(description = "Total energy consumed during the reporting period (in kWh).",
        example = "125.3")
        double totalEnergyConsumed,

        @Schema(description = "Average daily energy consumption (in kWh).",
        example = "12.5")
        double averageDailyConsumption,

        @Schema(description = "Start date of the reporting period.",
        example = "2025-10-01")
        LocalDate startDate,

        @Schema(description = "End date of the reporting period.",
        example = "2025-10-10")
        LocalDate endDate,

        @Schema(description = "Peak (maximum) energy consumption recorded in a single day (in kWh).",
        example = "18.9")
        double peakConsumption,

        @Schema(description = "Lowest (minimum) energy consumption recorded in a single day (in kWh).",
        example = "7.9")
        double minConsumption
) {
}
