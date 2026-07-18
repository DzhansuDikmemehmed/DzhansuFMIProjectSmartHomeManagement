package org.fmi.SmartHomeDeviceManagementSystem.config;

import org.fmi.SmartHomeDeviceManagementSystem.entities.UserDetailsImpl;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuration class that defines beans related to user authentication and password management.
 * <p>
 * Provides:
 * <ul>
 *     <li>UserDetailsService: loads user-specific data by email.</li>
 *     <li>AuthenticationManager: handles authentication operations.</li>
 *     <li>PasswordEncoder: encodes passwords using BCrypt.</li>
 * </ul>
 * </p>
 */
@Configuration
@RequiredArgsConstructor
public class AuthenticationConfig {

    private final UserRepository userRepository;

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByEmail(username)
                .map(UserDetailsImpl::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
