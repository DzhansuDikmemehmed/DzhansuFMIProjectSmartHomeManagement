package org.fmi.SmartHomeDeviceManagementSystem.controllers;

import org.fmi.SmartHomeDeviceManagementSystem.services.AuthenticationService;
import org.fmi.SmartHomeDeviceManagementSystem.services.GoogleOAuthService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.AuthResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.LoginRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.RegisterRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.UserResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.InvalidRefreshTokenException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;

/**
 * REST controller for handling authentication operations such as registration and login.
 * <p>
 * Provides endpoints for:
 * <ul>
 *     <li>Registering a new user and returning a JWT token.</li>
 *     <li>Authenticating an existing user and returning a JWT token.</li>
 * </ul>
 * </p>
 * <p>
 * This controller delegates the actual authentication logic to {@link AuthenticationService}.
 * </p>
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final GoogleOAuthService googleOAuthService;

    @Operation(
            summary = "Register a new user",
            description = "Creates a new user account and returns JWT token that can be used for authenticated requests.",
            responses = {
                    @ApiResponse(
                            description = "User successfully registered",
                            responseCode = "201"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid registration data"
                    )
            }
    )
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponseDTO register(@RequestBody @Valid RegisterRequestDTO registerRequestDTO, HttpServletResponse response) {
        AuthResponseDTO register = authenticationService.register(registerRequestDTO);
        setAccessTokenCookie(response, register.token());
        setRefreshTokenCookie(response, register.refreshToken());
        return register;
    }

    @Operation(
            summary = "User login",
            description = "Authenticates a user with email and password. Returns a JWT token if the credentials are valid.",
            responses = {
                    @ApiResponse(
                            description = "Login successful",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            responseCode = "401",
                            description = "Invalid email or password"
                    )
            }
    )
    @PostMapping("/login")
    public AuthResponseDTO login(@RequestBody @Valid LoginRequestDTO loginRequestDTO,
                                 HttpServletResponse response) {
        AuthResponseDTO authResponseDTO = authenticationService.login(loginRequestDTO);
        setAccessTokenCookie(response, authResponseDTO.token());
        setRefreshTokenCookie(response, authResponseDTO.refreshToken());
        return authResponseDTO;
    }

    @Operation(
            summary = "Refresh JWT access token",
            description = "Generates a new access token using a valid refresh token.",
            responses = {
                    @ApiResponse(
                            description = "Token refreshed successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Invalid or expired refresh token",
                            responseCode = "401"
                    )
            }
    )
    @PostMapping("/refresh-token")
    public AuthResponseDTO refreshToken(HttpServletRequest request,
                                        HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        String refreshToken = Optional.ofNullable(cookies)
                .stream()
                .flatMap(Arrays::stream)
                .filter(c -> c.getName().equals("refresh_token"))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new InvalidRefreshTokenException("No refresh token found"));
        AuthResponseDTO authResponseDTO = authenticationService.refreshToken(refreshToken);
        setAccessTokenCookie(response, authResponseDTO.token());
        return authResponseDTO;
    }

    @Operation(
            summary = "Logout current user",
            description = "Clears the JWT access and refresh tokens from cookies to log out  the current user.",
            responses = {
                    @ApiResponse(description = "Logout successful", responseCode = "204")
            }
    )
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletResponse response) {
        clearCookie(response, "access_token");
        clearCookie(response, "refresh_token");
    }

    @Operation(
            summary = "Get current authenticated user",
            description = "Returns information about the currently logged in user",
            responses = {
                    @ApiResponse(description = "Current user retrieved successfully", responseCode = "200"),
                    @ApiResponse(description = "No authenticated user", responseCode = "401")
            }
    )
    @GetMapping("/me")
    public UserResponseDTO getCurrentUser(HttpServletRequest request) {
        return authenticationService.getCurrentUserFromContext();
    }

    @Operation(
            summary = "Login with Google",
            description = "Authenticate a user using Google OAuth code and returns JWT tokens.",
            responses = {
                    @ApiResponse(description = "Login successful", responseCode = "200"),
                    @ApiResponse(description = "Invalid Google code", responseCode = "400")
            }
    )
    @GetMapping("/google/callback")
    public void loginWithGoogle(@RequestParam("code") String code,
                                HttpServletResponse response) throws IOException {
        AuthResponseDTO authResponseDTO = googleOAuthService.loginWithGoogleCode(code);
        setAccessTokenCookie(response, authResponseDTO.token());
        setRefreshTokenCookie(response, authResponseDTO.refreshToken());
        response.sendRedirect("http://localhost:4200/home");
    }
    private void setAccessTokenCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from("access_token", token)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("None")
                .maxAge(Duration.ofMinutes(15))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void setRefreshTokenCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from("refresh_token", token)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("None")
                .maxAge(Duration.ofDays(7))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearCookie(HttpServletResponse response, String name) {
        ResponseCookie cookie = ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(true)
                .path("/")
                .sameSite("None")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
