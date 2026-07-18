package org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules;


import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ConditionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


@Schema(description = "Data used to define a condition that must be met for a rule to be triggered.")
public record ConditionRequestDTO(
        @Schema(description = "The type of condition to evaluate.", example = "TEMPERATURE")
        @NotNull(message = "Condition type is required.")
        ConditionType conditionType,

        @Schema(description = "The parameter used to evaluate the condition (e.g. distance in meters, time range).",
                example = "5")
        @NotNull(message = "Parameter is required.")
        @Size(max = 50, message = "Parameter must be at most 50 characters.")
        String parameter
) {
}
