package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Schema(description = "DTO to register new group of devices in the system.")
public record DeviceGroupCreateDTO(
        @Schema(description = "The name of the device group.",
                example = "Living Room Lights")
        @NotBlank(message = "Group name is required.")
        String name,

        @Schema(description = "Optional description of the device group (between 30 and 500 characters).",
                example = "This group controls all smart lights in the living room, including ceiling lamps and ambient LEDs.")
        @Size(min = 30, max = 500, message = "Description must be between 30 and 500 characters.")
        String description,

        @Schema(description = "ID of the location where this group belongs.",
                example = "2b1f47f4-1a0b-4f2b-8e64-28b50ac9453a")
        UUID locationId,

        @Schema(description = "List of device IDs to include in this group.",
                example = "[\"d1a24e0f-7a3c-4a45-bb2e-f1cd90d46aef\", \"8f2d5c30-9b1e-4827-b320-b32b6d4dcf9f\"]")
        List<UUID> deviceIds
) {
    public DeviceGroupCreateDTO {
        if (deviceIds == null) {
            deviceIds = new ArrayList<>();
        }
    }
}
