package org.fmi.SmartHomeDeviceManagementSystem.controllers;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAccessDeniedHandler;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationEntryPoint;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationFilter;
import org.fmi.SmartHomeDeviceManagementSystem.config.RoleHierarchyConfig;
import org.fmi.SmartHomeDeviceManagementSystem.config.SecurityConfig;
import org.fmi.SmartHomeDeviceManagementSystem.services.AuthenticationService;
import org.fmi.SmartHomeDeviceManagementSystem.services.GoogleOAuthService;
import org.fmi.SmartHomeDeviceManagementSystem.services.JwtService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.AuthResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.LoginRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.RegisterRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.UserResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.EmailAlreadyExistsException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.InvalidRefreshTokenException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.PasswordNotMatchException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.UserRoleNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.Set;
import java.util.UUID;


@WebMvcTest(AuthenticationController.class)
@Import({SecurityConfig.class, RoleHierarchyConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
public class AuthenticationControllerTest {


    @MockitoBean
    private AuthenticationService authenticationService;


    @MockitoBean
    private GoogleOAuthService googleOAuthService;


    @Autowired
    private MockMvc mockMvc;


    @Autowired
    private ObjectMapper objectMapper;


    @MockitoBean
    private JwtService jwtService;


    @MockitoBean
    private UserDetailsService userDetailsService;


    @Test
    void testRegister_shouldCreateNewUser_whenValid() throws Exception {
        //Given
        RegisterRequestDTO registerRequestDTO = createRegisterRequestDTO();
        when(authenticationService.register(registerRequestDTO)).thenReturn(createAuthResponseDTO());


        //When Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(cookie().exists("access_token"))
                .andExpect(cookie().exists("refresh_token"))
                .andExpect(cookie().httpOnly("access_token", true))
                .andExpect(jsonPath("$.userResponseDTO.firstName").value(registerRequestDTO.firstName()));
    }


    @Test
    void testRegister_shouldThrowException_whenDuplicateEmails() throws Exception {
        //Given
        RegisterRequestDTO registerRequestDTO = createRegisterRequestDTO();
        when(authenticationService.register(any(RegisterRequestDTO.class)))
                .thenThrow(new EmailAlreadyExistsException("Email is already registered"));


        //When Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }


    @Test
    void testRegister_shouldThrowException_whenNoRoles() throws Exception {
        //Given
        RegisterRequestDTO registerRequestDTO = createRegisterRequestDTO();
        when(authenticationService.register(any(RegisterRequestDTO.class)))
                .thenThrow(new UserRoleNotFoundException("Role USER not found"));


        //When Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }


    @Test
    void testRegister_shouldThrowException_whenPasswordsNotMatch() throws Exception {
        //Given
        RegisterRequestDTO registerRequestDTO =  new RegisterRequestDTO(
                "Dzhansu",
                "Dikmemehmed",
                "dzh@example.com",
                "0867825691",
                "Dzhansu_1!",
                "Dzhansu_0!"
        );
        when(authenticationService.register(any(RegisterRequestDTO.class)))
                .thenThrow(new PasswordNotMatchException("Passwords do not match"));


        //When Then
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }


    @Test
    void testLogin_shouldReturnCorrectResponse_whenCredentialsAreValid() throws Exception {
        //Given
        LoginRequestDTO loginRequestDTO = createLoginRequestDTO();
        when(authenticationService.login(loginRequestDTO)).thenReturn(createAuthResponseDTO());


        //When Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("access_token"))
                .andExpect(cookie().exists("refresh_token"))
                .andExpect(cookie().httpOnly("access_token", true))
                .andExpect(jsonPath("$.userResponseDTO.email").value("dzh@example.com"))
                .andExpect(jsonPath("$.userResponseDTO.firstName").value("Dzhansu"));
    }


    @Test
    void testLogin_shouldThrowException_whenCredentialsAreInvalid() throws Exception {
        //Given
        LoginRequestDTO loginRequestDTO = createLoginRequestDTO();
        when(authenticationService.login(any(LoginRequestDTO.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));


        //When Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Bad credentials"));
    }


    @Test
    void testLogin_shouldThrowException_whenNoSuchUserExists() throws Exception {
        //Given
        LoginRequestDTO loginRequestDTO = createLoginRequestDTO();
        when(authenticationService.login(any(LoginRequestDTO.class)))
                .thenThrow(new UsernameNotFoundException("User not found"));


        //When Then
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequestDTO)))
                .andExpect(jsonPath("$.status").value(404));
    }


    @Test
    void testRefreshToken_shouldReturnNewAccessToken_whenValidToken() throws Exception {
        //Given
        String refreshToken = "validRefreshToken";
        when(authenticationService.refreshToken(refreshToken)).thenReturn(createAuthResponseDTO());


        //When Then
        mockMvc.perform(post("/auth/refresh-token")
                        .cookie(new Cookie("refresh_token", refreshToken)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("access_token"))
                .andExpect(cookie().httpOnly("access_token", true))
                .andExpect(jsonPath("$.userResponseDTO.firstName").value("Dzhansu"))
                .andExpect(jsonPath("$.refreshToken").value(refreshToken));
    }


    @Test
    void testRefreshToken_shouldThrowException_whenInvalidRefreshToken() throws Exception {
        //Given
        String refreshToken = "validRefreshToken";
        when(authenticationService.refreshToken(refreshToken)).thenThrow(new InvalidRefreshTokenException("Invalid refresh token"));


        //When Then
        mockMvc.perform(post("/auth/refresh-token")
                        .cookie(new Cookie("refresh_token", refreshToken)))
                .andExpect(status().isBadRequest());
    }


    @Test
    void testRefreshToken_shouldThrowException_whenUserNotFound() throws Exception {
        //Given
        String refreshToken = "validRefreshToken";
        when(authenticationService.refreshToken(refreshToken)).thenThrow(new UsernameNotFoundException("User not found"));


        //When Then
        mockMvc.perform(post("/auth/refresh-token")
                        .with(csrf())
                        .cookie(new Cookie("refresh_token", refreshToken)))
                .andExpect(status().isNotFound());
    }


    @Test
    void testLogout_shouldClearCookies_whenLogout() throws Exception {
        //When Then
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("access_token", 0))
                .andExpect(cookie().maxAge("refresh_token", 0))
                .andExpect(cookie().doesNotExist("other_cookie"));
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
                "validRefreshToken",
                createUserResponseDTO()
        );
    }


    private LoginRequestDTO createLoginRequestDTO() {
        return new LoginRequestDTO(
                "dzh@example.com",
                "Dzhansu_0!"
        );
    }
}


