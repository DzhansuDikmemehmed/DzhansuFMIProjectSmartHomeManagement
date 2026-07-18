package org.fmi.SmartHomeDeviceManagementSystem.services;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JwtServiceTest {

    private JwtService jwtService;

    @Mock
    private UserDetails userDetails;

    private static final String TEST_SECRET = "01234567890123456789012345678901";
    private static final long TEST_EXPIRATION = 1000 * 60 * 60;
    private static final long TEST_REFRESH_EXPIRATION = 1000 * 60 * 60 * 24;

    @BeforeEach
    void setUp() {
        when(userDetails.getUsername()).thenReturn("testUser");
        jwtService = new JwtService(TEST_SECRET, TEST_EXPIRATION, TEST_REFRESH_EXPIRATION);
    }

    @Test
    void testGenerateToken_shouldGenerate_whenWithoutExtraClaims() {
        //When
        String token = jwtService.generateToken(userDetails);

        //Then
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }

    @Test
    void testGenerateToken_shouldGenerateValidToken_whenWithExtraClaims() {
        //Given
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "ADMIN");

        //When
        String token = jwtService.generateToken(userDetails, extraClaims);

        //Then
        assertThat(token).isNotNull();
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
        assertThat(jwtService.extractUsername(token)).isEqualTo("testUser");
        Object roleClaim = jwtService.extractClaim(token, claims -> claims.get("role"));
        assertThat(roleClaim).isEqualTo("ADMIN");
    }

    @Test
    void testExtractAllClaims_shouldReturnClaimsFromToken_whenExtracting() {
        //Given
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "ADMIN");
        String token = jwtService.generateToken(userDetails, extraClaims);

        //When
        Claims claims = jwtService.extractAllClaims(token);

        //Then
        assertThat(claims).isNotNull();
        assertThat(claims.getSubject()).isEqualTo("testUser");
        assertThat(claims.get("role")).isEqualTo("ADMIN");
    }

    @Test
    void testExtractUsername_shouldExtract_when() {
        //Given
        String token = jwtService.generateToken(userDetails);

        //When
        String username = jwtService.extractUsername(token);

        //Then
        assertThat(username).isEqualTo("testUser");
    }
}
