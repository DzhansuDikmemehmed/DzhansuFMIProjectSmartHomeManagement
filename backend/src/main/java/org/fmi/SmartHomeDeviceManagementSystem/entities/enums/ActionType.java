package org.fmi.SmartHomeDeviceManagementSystem.entities.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        description = "Defines the set of possible actions that can be performed on a smart device."
)
public enum ActionType {
    @Schema(
            description = "Activates or powers on a device. ",
                    example = "Used for turning on a light bulb or starting a smart plug."
    )
    TURN_ON,

    @Schema(
            description = "Deactivates or powers off a device. ",
                    example = "Used for turning off a heater or switching off a light."
    )
    TURN_OFF,

    @Schema(
            description = "Opens a device or mechanism. ",
                    example = "Used for opening a garage door or smart blinds."
    )
    OPEN,

    @Schema(
            description = "Closes a device or mechanism. ",
                  example = "Used for closing a window or shutting a door."
    )
    CLOSE
}
