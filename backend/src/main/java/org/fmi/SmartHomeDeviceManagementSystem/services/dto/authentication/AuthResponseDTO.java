package org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned after user registration, containing a JWT token and user details.")
public record AuthResponseDTO(
        @Schema(
                description = "JWT authentication token returned after successful registration.",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        String token,

        @Schema(
                description = "JWT refresh token used to obtain a new access token without re-authentication. " +
                        "This token typically has a longer expiration than the access token.",
                example = "dGhpcyBpcyBhIHJlZnJlc2ggdG9rZW4gdGVzdC4uLg=="
        )
        String refreshToken,

        @Schema(
                description = "Details of the newly registered user."
        )
        UserResponseDTO userResponseDTO
) {
}
