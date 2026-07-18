package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Schema(description = "Information about a device group managed in the Smart Home system.")
public record DeviceGroupResponseDTO(
        @Schema(description = "Unique identifier of the device group.",
                example = "e3f1a33c-94c9-4c6d-a17c-46f589ebf812")
        @NotNull
        UUID id,

        @Schema(description = "The name of the device group.",
                example = "Living Room Lights")
        String name,

        @Schema(description = "Description of the device group.",
                example = "This group controls all smart lights in the living room, including ceiling and LED strip lights.")
        String description,

        @Schema(description = "The name of the location where this device group belongs.",
                example = "Living Room")
        String locationName,

        @Schema(description = "List of device names included in this group.",
                example = "[\"Ceiling Lamp\", \"LED Strip\", \"Table Lamp\"]")
        List<String> deviceNames
) {
    public DeviceGroupResponseDTO {
        if (deviceNames == null) {
            deviceNames = new ArrayList<>();
        }
    }
}
