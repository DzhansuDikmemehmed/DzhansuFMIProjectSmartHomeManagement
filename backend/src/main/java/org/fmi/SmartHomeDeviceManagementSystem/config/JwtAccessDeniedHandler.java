package org.fmi.SmartHomeDeviceManagementSystem.config;


import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;


import java.io.IOException;


/**
 * Handles access-denied errors for authenticated users lacking the required role/authority.
 * <p>
 * This is invoked by Spring Security when an authenticated user tries to access an endpoint
 * they don't have permission for, as opposed to {@link JwtAuthenticationEntryPoint}, which
 * handles requests with missing/invalid authentication.
 * </p>
 *
 * <p>
 * It returns an HTTP 403 (Forbidden) response, suitable for REST APIs.
 * </p>
 */
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden");
    }
}


