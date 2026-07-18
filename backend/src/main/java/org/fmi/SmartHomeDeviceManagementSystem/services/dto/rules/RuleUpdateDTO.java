package org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Schema(description = "Data used to update an existing automation rule. Devices, groups, conditions and actions are fully replaced.")
public record RuleUpdateDTO(
        @Schema(description = "The name of the rule.", example = "Turn off lights at night")
        @NotBlank(message = "Rule name is required.")
        @Size(max = 100, message = "Name must be at most 100 characters.")
        String name,

        @Schema(description = "Updated description of the rule (between 30 and 500 characters).",
                example = "Automatically turns off all living room lights every day after 23:00.")
        @Size(min = 30, max = 500, message = "Description must be between 30 and 500 characters.")
        String description,

        @Schema(description = "Updated list of device IDs this rule applies to.",
                example = "[\"d1a24e0f-7a3c-4a45-bb2e-f1cd90d46aef\"]")
        List<UUID> deviceIds,

        @Schema(description = "Updated list of device group IDs this rule applies to.",
                example = "[\"e3f1a33c-94c9-4c6d-a17c-46f589ebf812\"]")
        List<UUID> deviceGroupIds,

        @Schema(description = "Updated list of conditions that must be met for this rule to trigger.")
        @NotEmpty(message = "At least one condition is required.")
        @Valid
        List<ConditionRequestDTO> conditions,

        @Schema(description = "Updated list of actions to execute when this rule is triggered.")
        @NotEmpty(message = "At least one action is required.")
        @Valid
        List<ActionRequestDTO> actions
) {
    public RuleUpdateDTO {
        if (deviceIds == null) {
            deviceIds = new ArrayList<>();
        }
        if (deviceGroupIds == null) {
            deviceGroupIds = new ArrayList<>();
        }
        if (conditions == null) {
            conditions = new ArrayList<>();
        }
        if (actions == null) {
            actions = new ArrayList<>();
        }
    }
}
