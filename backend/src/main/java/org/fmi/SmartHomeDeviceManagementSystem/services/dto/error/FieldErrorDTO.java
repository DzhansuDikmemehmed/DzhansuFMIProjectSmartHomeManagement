package org.fmi.SmartHomeDeviceManagementSystem.services.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Represents a filed level validation error")
public record FieldErrorDTO(

        @Schema(description = "Name of field that failed validation", example = "ipAddress")
        String field,

        @Schema(description = "Validation error message for the field", example = "ipAddress must be valid.")
        String message
) {
}
