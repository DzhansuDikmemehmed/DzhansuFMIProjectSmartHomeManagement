package org.fmi.SmartHomeDeviceManagementSystem.entities.enums;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Represents the different types of smart home devices.
 * <p>
 * This enum is used to classify devices by their functionality.
 * </p>
 */
@Schema(
        description = "Specifies the type of a smart home device."
)
public enum DeviceType {
    @Schema(
            description = "Thermostat device used to regulate temperature. " ,
                   example = "Smart thermostat controlling HVAC systems."
    )
    THERMOSTAT,

    @Schema(
            description = "Smart light that can be turned on/off or dimmed.",
            example = "Wi-Fi enabled LED bulbs."
    )
    LIGHT,

    @Schema(
            description = "Security camera for monitoring areas.",
            example = "Indoor or outdoor IP cameras."
    )
    CAMERA,

    @Schema(
            description = "Smart lock for doors or cabinets. ",
                   example = "Keyless entry door locks."
    )
    LOCK,

    @Schema(
            description = "Smart plug or outlet that can be remotely controlled. ",
            example = "Turning appliances on/off."
    )
    SMART_PLUG,

    @Schema(
            description = "Smart speaker capable of playing audio and integrating with voice assistants. ",
                  example = "Amazon Echo, Google Nest Audio."
    )
    SPEAKER,

    @Schema(
            description = "Robotic vacuum cleaner. " ,
                 example =   "Automated floor cleaning devices."
    )
    ROBOT_VACUUM,

    @Schema(
            description = "Garage door opener device. " ,
                  example =  "Automated garage doors with remote control."
    )
    GARAGE_DOOR
}
