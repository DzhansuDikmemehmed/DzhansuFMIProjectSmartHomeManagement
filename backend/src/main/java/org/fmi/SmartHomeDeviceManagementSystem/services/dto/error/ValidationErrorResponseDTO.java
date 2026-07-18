package org.fmi.SmartHomeDeviceManagementSystem.services.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Represents a detailed response for validation errors")
public record ValidationErrorResponseDTO(

        @Schema(description = "Time when the error occurred", example = "2025-16-10T09:27:00")
        LocalDateTime localDateTime,

        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "Error summary", example = "Not found")
        String error,

        @Schema(description = "Detailed error message", example = "Device with ID d0h8033t-5hh2-14fc-bf63-1222fd130002 does not exist")
        String message,

        @Schema(description = "Request path where the error occurred", example = "/api/devices")
        String path,

        @Schema(description = "List of field-level validation errors")
        List<FieldErrorDTO> fieldErrors
) {
}
