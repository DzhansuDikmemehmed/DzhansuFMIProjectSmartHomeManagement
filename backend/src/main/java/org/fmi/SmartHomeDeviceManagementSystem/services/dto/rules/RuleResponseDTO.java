package org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Schema(description = "Information about an automation rule managed in the Smart Home system.")
public record RuleResponseDTO(
        @Schema(description = "Unique identifier of the rule.",
                example = "a1f1a33c-94c9-4c6d-a17c-46f589ebf812")
        @NotNull
        UUID id,

        @Schema(description = "The name of the rule.", example = "Turn off lights at night")
        String name,

        @Schema(description = "Description of the rule.",
                example = "Automatically turns off all living room lights every day after 23:00.")
        String description,

        @Schema(description = "Whether the rule is currently active.", example = "true")
        boolean isActive,

        @Schema(description = "Names of the devices this rule applies to.",
                example = "[\"Living Room Lamp\"]")
        List<String> deviceNames,

        @Schema(description = "Names of the device groups this rule applies to.",
                example = "[\"Living Room Lights\"]")
        List<String> deviceGroupNames,

        @Schema(description = "Conditions that must be met for this rule to trigger.")
        List<ConditionResponseDTO> conditions,

        @Schema(description = "Actions executed when this rule is triggered.")
        List<ActionResponseDTO> actions
) {
    public RuleResponseDTO {
        if (deviceNames == null) {
            deviceNames = new ArrayList<>();
        }
        if (deviceGroupNames == null) {
            deviceGroupNames = new ArrayList<>();
        }
        if (conditions == null) {
            conditions = new ArrayList<>();
        }
        if (actions == null) {
            actions = new ArrayList<>();
        }
    }
}


