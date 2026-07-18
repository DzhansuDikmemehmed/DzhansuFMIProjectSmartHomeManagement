package org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules;


import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ActionType;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.UUID;


@Schema(description = "Information about an action executed by a rule when it is triggered.")
public record ActionResponseDTO(
        @Schema(description = "Unique identifier of the action.",
                example = "b6f1a33c-94c9-4c6d-a17c-46f589ebf812")
        UUID id,

        @Schema(description = "The type of action performed.", example = "TURN_ON")
        ActionType actionType,

        @Schema(description = "The target of the action.", example = "Living Room Lamp")
        String target
) {
}
