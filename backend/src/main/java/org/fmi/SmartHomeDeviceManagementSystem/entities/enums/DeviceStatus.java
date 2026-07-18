package org.fmi.SmartHomeDeviceManagementSystem.entities.enums;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Represents the current status of a smart home device.
 * <p>
 * This enum helps track the operational state of devices in the system.
 * </p>
 */
@Schema(
        description = "Specifies the operational status of a smart home device."
)
public enum DeviceStatus {
    @Schema(
            description = "Device is active and fully operational. ",
                 example =   "A thermostat currently regulating temperature."
    )
    ACTIVE,

    @Schema(
            description = "Device is inactive and not in use. " ,
               example =     "A smart light switched off manually or scheduled."
    )
    INACTIVE,

    @Schema(
            description = "Device is under maintenance or being serviced. " ,
                 example =   "A security camera undergoing firmware upgrade."
    )
    MAINTENANCE,

    @Schema(
            description = "Device is offline and not communicating with the system. ",
                example =    "A smart plug that lost Wi-Fi connection."
    )
    OFFLINE,

    @Schema(
            description = "Device is online but may not be actively performing actions. " ,
                example =    "A smart speaker connected to the network but idle."
    )
    ONLINE
}
