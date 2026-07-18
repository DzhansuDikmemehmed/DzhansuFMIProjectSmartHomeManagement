package org.fmi.SmartHomeDeviceManagementSystem.entities.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        description = "Defines the type of condition that can trigger an action on a smart device.",
        example = "MOTION"
)
public enum ConditionType {
    @Schema(
            description = "Trigger based on the distance to an object or user. ",
                   example = "Turn on lights when a person approaches within 2 meters."
    )
    DISTANCE,

    @Schema(
            description = "Trigger based on a specific time or schedule. " ,
                  example =  "Start the coffee machine at 7:00 AM."
    )
    TIME,

    @Schema(
            description = "Trigger based on motion detection. " ,
                example = "Activate a security camera when movement is detected in a room."
    )
    MOTION,

    @Schema(
            description = "Trigger based on temperature measurements. ",
                 example =   "Turn on the heater if the room temperature drops below 18°C."
    )
    TEMPERATURE
}
