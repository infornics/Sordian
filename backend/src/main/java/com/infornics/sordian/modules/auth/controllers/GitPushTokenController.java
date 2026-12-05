package com.infornics.sordian.modules.auth.controllers;

import com.infornics.sordian.modules.auth.services.GitPushTokenService;
import com.infornics.sordian.modules.auth.services.JwtTokenService;
import java.util.Map;
import java.util.UUID;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/tokens")
@RequiredArgsConstructor
public class GitPushTokenController {

    private final GitPushTokenService tokenService;
    private final JwtTokenService jwtTokenService;

    @PostMapping
    public ResponseEntity<?> createToken(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            @RequestBody(required = false) CreateTokenRequest request) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Missing Bearer token"));
        }
        try {
            UUID userId = jwtTokenService.verifyAndGetUserId(authHeader.substring("Bearer ".length()));
            String name = request != null ? request.getName() : "default";
            String rawToken = tokenService.issueToken(userId, name);
            return ResponseEntity.ok(Map.of("token", rawToken, "name", name != null ? name : "default"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @Data
    public static class CreateTokenRequest {
        private String name;
    }
}
