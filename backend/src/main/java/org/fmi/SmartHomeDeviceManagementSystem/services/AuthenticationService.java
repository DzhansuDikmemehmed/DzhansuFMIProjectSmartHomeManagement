package org.fmi.SmartHomeDeviceManagementSystem.services;

import org.fmi.SmartHomeDeviceManagementSystem.entities.UserDetailsImpl;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Role;
import org.fmi.SmartHomeDeviceManagementSystem.entities.User;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.RoleRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.UserRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.UserResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.AuthResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.LoginRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.RegisterRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.EmailAlreadyExistsException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.InvalidRefreshTokenException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.PasswordNotMatchException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.UserRoleNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType.ROLE_USER;

/**
 * Service responsible for handling user authentication and registration.
 * <p>
 * Provides methods to register new users, authenticate existing users,
 * and generate JWT tokens for authorized requests.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final UserMapper userMapper;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    public AuthResponseDTO register(RegisterRequestDTO registerRequestDTO) {
        validateRegistration(registerRequestDTO);
        User user = userMapper.toUser(registerRequestDTO);
        user.setPassword(passwordEncoder.encode(registerRequestDTO.password()));
        Role userRole = roleRepository.findByName(ROLE_USER)
                .orElseThrow(() -> new UserRoleNotFoundException("Role USER not found"));
        user.getRoles().add(userRole);
        User savedUser = userRepository.save(user);
        UserResponseDTO responseDTO = userMapper.toResponseDTO(savedUser);
        UserDetailsImpl userDetails = new UserDetailsImpl(savedUser);
        String token = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        return new AuthResponseDTO(token, refreshToken, responseDTO);
    }

    public AuthResponseDTO login(LoginRequestDTO loginRequestDTO) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginRequestDTO.email(), loginRequestDTO.password()
        ));
        User user = userRepository.findByEmail(loginRequestDTO.email())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        String token = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        UserResponseDTO responseDTO = userMapper.toResponseDTO(user);
        return new AuthResponseDTO(token, refreshToken, responseDTO);
    }

    public AuthResponseDTO refreshToken(String refreshToken) {
        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        if (!jwtService.isTokenValid(refreshToken, userDetails)) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }
        String newAccessToken = jwtService.generateToken(userDetails);
        UserResponseDTO responseDTO = userMapper.toResponseDTO(user);
        return new AuthResponseDTO(newAccessToken, refreshToken, responseDTO);
    }

    public UserResponseDTO getCurrentUserFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() == "anonymousUser") {
            return null;
        }
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userMapper.toResponseDTO(userDetails.getUser());
    }

    public AuthResponseDTO loginWithGoogle(String email, String firstName, String lastName, String avatarUrl) {
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setAvatarUrl(avatarUrl);
            Role userRole = roleRepository.findByName(ROLE_USER)
                    .orElseThrow(() -> new UserRoleNotFoundException("Role USER not found"));
            newUser.getRoles().add(userRole);
            return userRepository.save(newUser);
        });
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        String token = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        UserResponseDTO responseDTO = userMapper.toResponseDTO(user);
        return new AuthResponseDTO(token, refreshToken, responseDTO);
    }

    private void validateRegistration(RegisterRequestDTO registerRequestDTO) {
        if (!registerRequestDTO.password().equals(registerRequestDTO.confirmPassword())){
            throw new PasswordNotMatchException("Passwords do not match");
        }
        if(userRepository.findByEmail(registerRequestDTO.email()).isPresent()) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }
    }
}
