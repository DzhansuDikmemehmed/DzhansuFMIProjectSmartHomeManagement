package org.fmi.SmartHomeDeviceManagementSystem.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Entry point for handling unauthorized access to protected resources.
 * <p>
 * This class is invoked by Spring Security when an unauthenticated user
 * tries to access an endpoint that requires authentication.
 * </p>
 *
 * <p>
 * It returns an HTTP 401 (Unauthorized) response instead of redirecting
 * the client to a login page, which is suitable for REST APIs.
 * </p>
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
    }
}
