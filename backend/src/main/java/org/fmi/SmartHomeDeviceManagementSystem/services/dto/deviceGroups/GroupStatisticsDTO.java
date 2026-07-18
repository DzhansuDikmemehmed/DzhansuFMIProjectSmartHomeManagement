package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.UUID;

@Schema(description = "Aggregated statistics for a device group")
public record GroupStatisticsDTO(
        @Schema(description = "Unique identifier of the device group",
        example = "c0a80101-7e6d-4b5b-bd52-3d56a1c7e29a")
        @NotNull
        UUID groupId,

        @Schema(description = "Name of the device group", example = "Living Room Lights")
        @NotBlank
        String groupName,

        @Schema(description = "Total number of devices in the group", example = "8")
        @PositiveOrZero
        int totalDevices,

        @Schema(description = "Number of active devices in the group", example = "5")
        @PositiveOrZero
        long activeDevices,

        @Schema(description = "Total energy consumption (in kWh) for all devices in the group", example = "42.7")
        @PositiveOrZero
        double totalEnergyConsumption,

        @Schema(description = "Average device runtime (in minutes) calculated across all devices", example = "36")
        @PositiveOrZero
        double averageRuntimeInMinutes
) {
}
