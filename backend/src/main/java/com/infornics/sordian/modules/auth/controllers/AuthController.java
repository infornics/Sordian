package com.infornics.sordian.modules.auth.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.infornics.sordian.modules.auth.models.User;
import com.infornics.sordian.modules.auth.repositories.UserRepository;
import com.infornics.sordian.modules.auth.services.JwtTokenService;
import com.infornics.sordian.modules.auth.services.OAuthAuthService;
import com.infornics.sordian.modules.auth.services.OAuthAuthService.AuthResult;
import com.infornics.sordian.modules.auth.services.OAuthAuthService.OAuthProviderConflictException;
import java.util.Map;
import java.util.UUID;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final OAuthAuthService oAuthAuthService;
    private final JwtTokenService jwtTokenService;
    private final UserRepository userRepository;
    private final RestClient.Builder restClientBuilder;

    @Value("${sordian.auth.github.client-id:}")
    private String githubClientId;

    @Value("${sordian.auth.github.client-secret:}")
    private String githubClientSecret;

    @Value("${sordian.auth.google.client-id:}")
    private String googleClientId;

    @Value("${sordian.auth.google.client-secret:}")
    private String googleClientSecret;

    @PostMapping("/oauth/{provider}/callback")
    public ResponseEntity<?> oauthCallback(
            @PathVariable String provider,
            @RequestBody OAuthCallbackRequest request) {
        try {
            RestClient client = restClientBuilder.build();
            AuthResult result;
            if ("github".equalsIgnoreCase(provider)) {
                JsonNode tokenRes = client.post()
                        .uri("https://github.com/login/oauth/access_token")
                        .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of(
                                "client_id", githubClientId,
                                "client_secret", githubClientSecret,
                                "code", request.getCode(),
                                "redirect_uri", request.getRedirectUri()))
                        .retrieve()
                        .body(JsonNode.class);
                String accessToken = tokenRes != null && tokenRes.has("access_token")
                        ? tokenRes.get("access_token").asText() : null;
                if (accessToken == null || accessToken.isBlank()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("error", "GitHub OAuth token exchange failed"));
                }

                JsonNode ghUser = client.get()
                        .uri("https://api.github.com/user")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                        .retrieve()
                        .body(JsonNode.class);

                String email = ghUser != null && ghUser.hasNonNull("email") ? ghUser.get("email").asText() : null;
                if (email == null || email.isBlank()) {
                    JsonNode emails = client.get()
                            .uri("https://api.github.com/user/emails")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                            .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                            .retrieve()
                            .body(JsonNode.class);
                    if (emails != null && emails.isArray()) {
                        for (JsonNode e : emails) {
                            if (e.path("primary").asBoolean(false) && e.hasNonNull("email")) {
                                email = e.get("email").asText();
                                break;
                            }
                        }
                    }
                }
                if (email == null || email.isBlank()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Could not retrieve GitHub email"));
                }

                String id = ghUser.get("id").asText();
                String name = ghUser.hasNonNull("name") ? ghUser.get("name").asText() : ghUser.get("login").asText();
                String avatar = ghUser.hasNonNull("avatar_url") ? ghUser.get("avatar_url").asText() : null;
                result = oAuthAuthService.loginWithOAuthProfile("GITHUB", id, email, name, avatar);
            } else if ("google".equalsIgnoreCase(provider)) {
                MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
                form.add("client_id", googleClientId);
                form.add("client_secret", googleClientSecret);
                form.add("code", request.getCode());
                form.add("redirect_uri", request.getRedirectUri());
                form.add("grant_type", "authorization_code");

                JsonNode tokenRes = client.post()
                        .uri("https://oauth2.googleapis.com/token")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body(form)
                        .retrieve()
                        .body(JsonNode.class);
                String accessToken = tokenRes != null && tokenRes.has("access_token")
                        ? tokenRes.get("access_token").asText() : null;
                if (accessToken == null || accessToken.isBlank()) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("error", "Google OAuth token exchange failed"));
                }

                JsonNode gUser = client.get()
                        .uri("https://www.googleapis.com/oauth2/v3/userinfo")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .retrieve()
                        .body(JsonNode.class);

                String id = gUser.get("sub").asText();
                String email = gUser.get("email").asText();
                String name = gUser.hasNonNull("name") ? gUser.get("name").asText() : email;
                String avatar = gUser.hasNonNull("picture") ? gUser.get("picture").asText() : null;
                result = oAuthAuthService.loginWithOAuthProfile("GOOGLE", id, email, name, avatar);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Unsupported OAuth provider: " + provider));
            }

            return ResponseEntity.ok(Map.of("token", result.token(), "user", result.user()));
        } catch (OAuthProviderConflictException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/oauth/{provider}")
    public ResponseEntity<?> oauthLogin(
            @PathVariable String provider,
            @RequestBody OAuthLoginRequest request) {
        try {
            AuthResult result = oAuthAuthService.loginWithOAuthProfile(
                    provider,
                    request.getProviderUserId(),
                    request.getEmail(),
                    request.getName(),
                    request.getAvatarUrl());
            return ResponseEntity.ok(Map.of(
                    "token", result.token(),
                    "user", result.user()));
        } catch (OAuthProviderConflictException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Missing Bearer token"));
        }
        try {
            UUID userId = jwtTokenService.verifyAndGetUserId(authHeader.substring("Bearer ".length()));
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not found"));
            }
            return ResponseEntity.ok(user);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @Data
    public static class OAuthCallbackRequest {
        private String code;
        private String redirectUri;
    }

    @Data
    public static class OAuthLoginRequest {
        private String providerUserId;
        private String email;
        private String name;
        private String avatarUrl;
    }
}
