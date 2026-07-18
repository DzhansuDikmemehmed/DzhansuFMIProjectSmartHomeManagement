package org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules;


import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ActionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


@Schema(description = "Data used to define an action executed by a rule when it is triggered.")
public record ActionRequestDTO(
        @Schema(description = "The type of action to perform.", example = "TURN_ON")
        @NotNull(message = "Action type is required.")
        ActionType actionType,

        @Schema(description = "The target of the action (device identifier or group name).",
                example = "d1a24e0f-7a3c-4a45-bb2e-f1cd90d46aef")
        @NotBlank(message = "Target is required.")
        String target
) {
}
