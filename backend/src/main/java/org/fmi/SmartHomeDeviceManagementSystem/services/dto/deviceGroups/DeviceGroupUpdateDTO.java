package org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Schema(description = "Data used to update an existing device group.")
public record DeviceGroupUpdateDTO(
        @Schema(description = "Updated description of the device group (optional, between 30 and 500 characters).",
                example = "This group now includes the newly installed LED strips behind the TV.")
        @Size(min = 30, max = 150, message = "Description must be between 30 and 500 characters.")
        String description,

        @Schema(description = "Updated location ID of the device group (optional).",
                example = "3b2a7cde-4a9b-4e7d-bb7d-ffaf4e38f8a9")
        UUID locationId,

        @Schema(description = "Updated list of device IDs in this group (optional).",
                example = "[\"d1a24e0f-7a3c-4a45-bb2e-f1cd90d46aef\", \"8f2d5c30-9b1e-4827-b320-b32b6d4dcf9f\"]")
        List<UUID> deviceIds
) {
    public DeviceGroupUpdateDTO {
        if (deviceIds == null) {
            deviceIds = new ArrayList<>();
        }
    }
}
