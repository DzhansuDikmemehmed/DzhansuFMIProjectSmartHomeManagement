package org.fmi.SmartHomeDeviceManagementSystem.services;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType.ROLE_USER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.fmi.SmartHomeDeviceManagementSystem.entities.UserDetailsImpl;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Role;
import org.fmi.SmartHomeDeviceManagementSystem.entities.User;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.RoleRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.UserRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.AuthResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.LoginRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.RegisterRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.UserResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.EmailAlreadyExistsException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.InvalidRefreshTokenException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.PasswordNotMatchException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.UserRoleNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class AuthenticationServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void testRegister_shouldReturnAuthResponseDTO_whenUserIsCreatedSuccessfully() {
        //Given
        RegisterRequestDTO registerRequestDTO = createRegisterRequestDTO();
        User user = new User();
        user.setEmail(registerRequestDTO.email());
        Role role = new Role();
        role.setName(ROLE_USER);

        when(userRepository.findByEmail(registerRequestDTO.email())).thenReturn(Optional.empty());
        when(roleRepository.findByName(ROLE_USER)).thenReturn(Optional.of(role));
        when(userMapper.toUser(registerRequestDTO)).thenReturn(user);
        when(passwordEncoder.encode(registerRequestDTO.password())).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponseDTO(user)).thenReturn(createUserResponseDTO());
        when(jwtService.generateToken(any())).thenReturn("token");

        //When
        AuthResponseDTO response = authenticationService.register(registerRequestDTO);

        //Then
        assertThat(response.token()).isEqualTo("token");
        assertThat(response.userResponseDTO().email()).isEqualTo("dzh@example.com");
        verify(userRepository).findByEmail(registerRequestDTO.email());
        verify(userMapper).toUser(registerRequestDTO);
        verify(passwordEncoder).encode(registerRequestDTO.password());
        verify(userMapper).toResponseDTO(user);
    }

    @Test
    void testRegister_shouldReturnEmailAlreadyExistsException_whenUserAlreadyExists() {
        //Given
        RegisterRequestDTO registerRequestDTO = createRegisterRequestDTO();
        User user = new User();
        user.setEmail(registerRequestDTO.email());
        when(userRepository.findByEmail(registerRequestDTO.email())).thenReturn(Optional.of(user));

        //When Then
        assertThatThrownBy(() -> authenticationService.register(registerRequestDTO))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessage("Email is already registered");
    }

    @Test
    void testRegister_shouldUserRoleNotFoundException_whenUserHasNoRole() {
        //Given
        RegisterRequestDTO registerRequestDTO = createRegisterRequestDTO();
        User user = new User();
        user.setEmail(registerRequestDTO.email());
        when(userRepository.findByEmail(registerRequestDTO.email())).thenReturn(Optional.empty());
        when(userMapper.toUser(registerRequestDTO)).thenReturn(user);
        when(roleRepository.findByName(ROLE_USER)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> authenticationService.register(registerRequestDTO))
                .isInstanceOf(UserRoleNotFoundException.class)
                .hasMessage("Role USER not found");
    }

    @Test
    void testRegister_shouldPasswordNotMatchException_whenPasswordsNotMatch() {
        //Given
        RegisterRequestDTO registerRequestDTO = new RegisterRequestDTO(
                "Dzhansu",
                "Dikmemehmed",
                "dzh@example.com",
                "0867825691",
                "Dzhansu_0!",
                "Dzhansu_1!"
        );

        //When Then
        assertThatThrownBy(() -> authenticationService.register(registerRequestDTO))
                .isInstanceOf(PasswordNotMatchException.class)
                .hasMessage("Passwords do not match");
    }

    @Test
    void testLogin_shouldReturnAuthenticationResponseDTO_whenUserLoginSuccessfully() {
        //Given
        LoginRequestDTO loginRequestDTO = createLoginRequestDTO();
        User user = new User();
        user.setEmail("dzh@example.com");
        UserDetailsImpl userDetails = new UserDetailsImpl(user);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        when(authenticationManager.authenticate(any())).thenReturn(authenticationToken);
        when(userRepository.findByEmail(loginRequestDTO.email())).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(UserDetailsImpl.class))).thenReturn("mocked-token");
        when(userMapper.toResponseDTO(user)).thenReturn(createUserResponseDTO());

        //When
        AuthResponseDTO authResponseDTO = authenticationService.login(loginRequestDTO);

        //Then
        assertThat(authResponseDTO.token()).isEqualTo("mocked-token");
        assertThat(authResponseDTO.userResponseDTO().email()).isEqualTo("dzh@example.com");
        verify(userRepository).findByEmail(loginRequestDTO.email());
        verify(userMapper).toResponseDTO(user);
    }

    @Test
    void testLogin_shouldReturnUsernameNotFoundException_whenSuchUserNotExists() {
        //Given
        LoginRequestDTO loginRequestDTO = createLoginRequestDTO();
        when(userRepository.findByEmail(loginRequestDTO.email())).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> authenticationService.login(loginRequestDTO))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    @Test
    void testLogin_shouldThrowException_whenAuthenticationFails() {
        //Given
        LoginRequestDTO loginRequestDTO = createLoginRequestDTO();
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        //When Then
        assertThatThrownBy(() -> authenticationService.login(loginRequestDTO))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid credentials");
    }

    @Test
    void testRefreshToken_shouldReturnNewAccessToken_whenValidToken() {
        //Given
        String refreshToken = "validRefreshToken";
        String email = "test@example.com";
        User user = new User();
        user.setEmail(email);
        when(jwtService.extractUsername(refreshToken)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtService.isTokenValid(eq(refreshToken), any(UserDetailsImpl.class))).thenReturn(true);
        when(jwtService.generateToken(any(UserDetailsImpl.class))).thenReturn("newAccessToken");

        //When
        AuthResponseDTO authResponseDTO = authenticationService.refreshToken(refreshToken);

        //Then
        assertThat(authResponseDTO.refreshToken()).isEqualTo(refreshToken);
        assertThat(authResponseDTO.token()).isEqualTo("newAccessToken");
        verify(jwtService).extractUsername(refreshToken);
    }

    @Test
    void testRefreshToken_shouldThrowException_whenTokenIsInvalid() {
        //Given
        String refreshToken = "validRefreshToken";
        String email = "test@example.com";
        User user = new User();
        user.setEmail(email);
        when(jwtService.extractUsername(refreshToken)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtService.isTokenValid(eq(refreshToken), any(UserDetailsImpl.class))).thenReturn(false);

        //When Then
        assertThatThrownBy(() -> authenticationService.refreshToken(refreshToken))
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessage("Invalid refresh token");
    }

    @Test
    void testRefreshToken_shouldThrowException_whenUserNotFound() {
        //Given
        String refreshToken = "validRefreshToken";
        String email = "test@example.com";
        when(jwtService.extractUsername(refreshToken)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> authenticationService.refreshToken(refreshToken))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    private LoginRequestDTO createLoginRequestDTO() {
        return new LoginRequestDTO(
                "dzh@example.com",
                "Dzhansu_0!"
        );
    }

    private RegisterRequestDTO createRegisterRequestDTO() {
        return new RegisterRequestDTO(
                "Dzhansu",
                "Dikmemehmed",
                "dzh@example.com",
                "0867825691",
                "Dzhansu_0!",
                "Dzhansu_0!"
        );
    }
    private UserResponseDTO createUserResponseDTO() {
        return new UserResponseDTO(
                UUID.randomUUID(),
                "Dzhansu",
                "Dikmemehmed",
                "dzh@example.com",
                "0867825691",
                Set.of("USER"),
                "http:link"
        );
    }

    private AuthResponseDTO createAuthResponseDTO() {
        return new AuthResponseDTO(
                "tokentokentoken",
              "refreshToken",
              createUserResponseDTO()
        );
    }
}
