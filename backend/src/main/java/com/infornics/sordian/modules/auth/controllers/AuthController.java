package com.infornics.sordian.modules.auth.controllers;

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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final OAuthAuthService oAuthAuthService;
    private final JwtTokenService jwtTokenService;
    private final UserRepository userRepository;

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
    public static class OAuthLoginRequest {
        private String providerUserId;
        private String email;
        private String name;
        private String avatarUrl;
    }
}
