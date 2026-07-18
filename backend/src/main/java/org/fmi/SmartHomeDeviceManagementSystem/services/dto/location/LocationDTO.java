package org.fmi.SmartHomeDeviceManagementSystem.services.dto.location;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;
@Schema(description = "Represents a location within the smart home environment.")
public record LocationDTO(
        @Schema(description = "Unique identifier of the location.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID locationId,
        @Schema(description = "Readable name of the location.", example = "Living Room")
        String name
) {
}

