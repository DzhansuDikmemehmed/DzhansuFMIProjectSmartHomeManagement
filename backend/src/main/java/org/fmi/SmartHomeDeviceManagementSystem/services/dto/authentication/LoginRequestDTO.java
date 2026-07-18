package org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for user login.")
public record LoginRequestDTO(
        @Schema(
                description = "Registered email address of the user.",
                example = "john.doe@example.com"
        )
        @NotBlank(message = "Email must not be blank")
        String email,
        @Schema(
                description = "User's account password.",
                example = "StrongPass123!"
        )
        @NotBlank(message = "Password must not be blank")
        String password
) {
}
