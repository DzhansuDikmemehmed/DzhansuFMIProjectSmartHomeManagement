package org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidPassword;
import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidPhone;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request body for registering a new user.")
public record RegisterRequestDTO(

        @Schema(
                description = "User's first name",
                example = "John"
        )
        @NotBlank(message = "First name must not be blank.")
        String firstName,

        @Schema(
                description = "User's last name",
                example = "Doe"
        )
        @NotBlank(message = "Last name must not be blank")
        String lastName,

        @Schema(
                description = "User's email address. Must be unique.",
                example = "john.doe@example.com"
        )
        @NotBlank(message = "Email must not be blank")
        @Email
        String email,

        @Schema(
                description = "User's phone number (optional but recommended).",
                example = "+359888123456"
        )
        @NotBlank(message = "Phone number must not be blank")
        @ValidPhone
        String phoneNumber,

        @Schema(
                description = "Password chosen by the user. Must meet security requirements.",
                example = "StrongPass123!"
        )
        @NotBlank(message = "Password must not be blank")
        @ValidPassword
        String password,

        @Schema(
                description = "Password confirmation field. Must match the password.",
                example = "StrongPass123!"
        )
        @NotBlank(message = "Confirm password must not be blank")
        @ValidPassword
        String confirmPassword
) {}
