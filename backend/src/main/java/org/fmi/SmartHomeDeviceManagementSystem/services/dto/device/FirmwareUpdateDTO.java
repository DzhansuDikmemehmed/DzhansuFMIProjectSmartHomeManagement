package org.fmi.SmartHomeDeviceManagementSystem.services.dto.device;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


import java.util.UUID;

@Schema(description = "Data used to update the firmware of a specific device.")
public record FirmwareUpdateDTO(
        @Schema(
                description = "Unique identifier of the device whose firmware should be updated.",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        @NotNull
        UUID id,

        @Schema(
                description = "The new firmware version to be installed on the device.",
                example = "v2.3.4"
        )
        @NotBlank
        String newFirmware) {
}
