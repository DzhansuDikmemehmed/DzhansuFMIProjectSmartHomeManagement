package org.fmi.SmartHomeDeviceManagementSystem.config;


import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import org.fmi.SmartHomeDeviceManagementSystem.services.JwtService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.List;


@SpringBootTest
@AutoConfigureMockMvc
public class SecurityConfigTest {


    @Autowired
    private MockMvc mockMvc;


    @Autowired
    private JwtService jwtService;


    @Value("${jwt.secret}")
    String secretKey;


    @MockitoBean
    private UserDetailsService userDetailsService;


    private String adminToken;


    @BeforeEach
    void setUp() {
        UserDetails adminUser = new User("admin", "password", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        adminToken = jwtService.generateToken(adminUser);
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(adminUser);
    }
    @Test
    void testApi_shouldAllowAccess_whenEndpointsAccessibleWithoutAuth() throws Exception {
        //When Then
        mockMvc.perform(get("/api/devices")
                        .cookie(new Cookie("access_token", adminToken)))
                .andExpect(status().isOk());
    }


    @Test
    void testApi_shouldReturn401_whenNoTokenProvided() throws Exception {
        //When Then
        mockMvc.perform(get("/api/devices"))
                .andExpect(status().isUnauthorized());
    }
}



