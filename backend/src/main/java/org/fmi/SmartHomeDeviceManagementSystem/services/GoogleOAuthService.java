package org.fmi.SmartHomeDeviceManagementSystem.services;

import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.AuthResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.GoogleTokenResponse;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.GoogleTokenExchangeException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class GoogleOAuthService {

    private static final String GOOGLE_TOKEN_URL = "https://oauth2.googleapis.com/token";
    private final JwtDecoder googleJwtDecoder;
    private final AuthenticationService authenticationService;

    @Value("${GOOGLE_CLIENT_ID:}")
    private String clientId;

    @Value("${GOOGLE_CLIENT_SECRET:}")
    private String clientSecret;

    @Value("${GOOGLE_REDIRECT_URI}")
    private String redirectUri;

    public AuthResponseDTO loginWithGoogleCode(String code) {
        GoogleTokenResponse googleTokenResponse = exchangeCodeForToken(code);
        Jwt jwt = googleJwtDecoder.decode(googleTokenResponse.idToken());
        String email = jwt.getClaimAsString("email");
        String firstName = jwt.getClaimAsString("given_name");
        String lastName = jwt.getClaimAsString("family_name");
        String avatarUrl = jwt.getClaimAsString("picture");
        return authenticationService.loginWithGoogle(email, firstName, lastName, avatarUrl);
    }

    private GoogleTokenResponse exchangeCodeForToken(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("grant_type", "authorization_code");
        body.add("redirect_uri", redirectUri);
        HttpEntity<?> entity = new HttpEntity<>(body, headers);
        ResponseEntity<GoogleTokenResponse> response =
                new RestTemplate().postForEntity(
                        GOOGLE_TOKEN_URL,
                        entity,
                        GoogleTokenResponse.class
                );
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw  new GoogleTokenExchangeException("Google token exchange failed");
        }
        return response.getBody();
    }
}
