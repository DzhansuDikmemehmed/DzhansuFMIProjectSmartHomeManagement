package org.fmi.SmartHomeDeviceManagementSystem.services.dto.device;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Schema(description = "Data used to update an existing device.")
public record DeviceUpdateDTO(
        @Schema(
                description = "Updated name of the device.",
                example = "Living Room Temperature Sensor"
        )
        @NotBlank(message = "Device name is required")
        String name,

        @Schema(
                description = "Updated manufacturer or brand of the device.",
                example = "Philips"
        )
        @NotBlank(message = "Manufacturer is required")
        String manufacturer,

        @Schema(
                description = "New operational status of the device.",
                example = "ACTIVE"
        )
        @NotNull(message = "Device status is required")
        DeviceStatus deviceStatus,

        @Schema(
                description = "Identifier of the new location where the device is placed, if changed.",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
        )
        UUID locationId,

        @Schema(
                description = "Updated firmware version of the device.",
                example = "v2.0.1"
        )
        String firmwareVersion,

        @Schema(
                description = "New installation date if the device was reinstalled.",
                example = "2025-10-15"
        )
        LocalDate installationDate,

        @Schema(
                description = "List of group identifiers the device belongs to. Can be empty.",
                example = "[\"a1b2c3d4-5678-90ab-cdef-1234567890ab\", \"22345678-9abc-def0-1234-567890abcdef\"]"
        )
        List<UUID> groupIds) {

    public DeviceUpdateDTO {
        if (groupIds == null) {
            groupIds = new ArrayList<>();
        }
    }
}
