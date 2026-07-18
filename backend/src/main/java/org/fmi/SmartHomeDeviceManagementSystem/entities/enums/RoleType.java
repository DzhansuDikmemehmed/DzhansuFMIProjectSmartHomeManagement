package org.fmi.SmartHomeDeviceManagementSystem.entities.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User role type in the system")
public enum RoleType {
    @Schema(
            description = "Standard user with limited access",
            example =  "ROLE_USER"
    )
    ROLE_USER,

    @Schema(
            description = "Administrator with full access",
            example = "ROLE_ADMIN"
    )
    ROLE_ADMIN
}
