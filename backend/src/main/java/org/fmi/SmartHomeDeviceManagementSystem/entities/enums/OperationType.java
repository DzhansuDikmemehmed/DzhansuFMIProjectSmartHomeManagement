package org.fmi.SmartHomeDeviceManagementSystem.entities.enums;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Represents the operation state of a device
 * for usage statistics tracking.
 */
@Schema(
        description = "Indicates the operational state of a device for monitoring and statistics."
)
public enum OperationType {
    @Schema(
            description = "Device is currently active or turned on. ",
                  example =  "A light bulb or speaker currently operating."
    )
    ON,

    @Schema(
            description = "Device is currently inactive or turned off. ",
                   example = "A smart plug or thermostat that is powered down."
    )
    OFF,

    @Schema(
            description = "Device is in standby or low-power mode. ",
                 example =   "A TV or HVAC system waiting to be activated."
    )
    STANDBY
}
