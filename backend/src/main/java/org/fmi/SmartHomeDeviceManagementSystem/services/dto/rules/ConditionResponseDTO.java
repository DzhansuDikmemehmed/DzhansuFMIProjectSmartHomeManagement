package org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules;


import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ConditionType;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.UUID;


@Schema(description = "Information about a condition that must be met for a rule to be triggered.")
public record ConditionResponseDTO(
        @Schema(description = "Unique identifier of the condition.",
                example = "c7f1a33c-94c9-4c6d-a17c-46f589ebf812")
        UUID id,

        @Schema(description = "The type of condition evaluated.", example = "TEMPERATURE")
        ConditionType conditionType,

        @Schema(description = "The parameter used to evaluate the condition.", example = "5")
        String parameter
) {
}
