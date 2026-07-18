package org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request object containing the refresh token used to generate a new access token.")
public record RefreshTokenRequestDTO(
        @Schema(
                description = "The refresh token previously issued to the user.",
                example = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOIiwiaWF0IjoxNzY1MzQmB6_8_7pNvrEHRo-23XA"
        )
        String refreshToken
) {
}
