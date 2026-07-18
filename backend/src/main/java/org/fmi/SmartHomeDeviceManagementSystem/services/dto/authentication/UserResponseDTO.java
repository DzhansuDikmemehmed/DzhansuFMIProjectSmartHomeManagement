package org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;
import java.util.UUID;

@Schema(description = "DTO containing public information about the user.")
public record UserResponseDTO(

        @Schema(
                description = "Unique identifier of the user.",
                example = "c74b4c96-0d91-4c5a-8ab7-88a1d5b2e3d2"
        )
        UUID id,

        @Schema(
                description = "User's first name",
                example = "John"
        )
        String firstName,

        @Schema(
                description = "User's last name",
                example = "Doe"
        )
        String lastName,

        @Schema(
                description = "User's email address. Must be unique.",
                example = "john.doe@example.com"
        )
        String email,

        @Schema(
                description = "User's phone number (optional but recommended).",
                example = "+359888123456"
        )
        String phoneNumber,

        @Schema(
                description = "List of roles assigned to the user.",
                example = "[\"ADMIN\", \"USER\"]"
        )
        Set<String> roles,

        @Schema(
                description = "User profile picture URL (may be null if none).",
                example = "https://lh3.googleusercontent.com/a/ACg8ocJ.."
        )
        String avatarUrl
) {
}
