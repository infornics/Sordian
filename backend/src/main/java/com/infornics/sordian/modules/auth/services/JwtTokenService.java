package com.infornics.sordian.modules.auth.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.infornics.sordian.modules.auth.models.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Issues and verifies HMAC-SHA256 session JWTs for authenticated Sordian users.
 */
@Service
public class JwtTokenService {

    private static final Base64.Encoder B64_URL = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_URL_DEC = Base64.getUrlDecoder();
    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final String jwtSecret;
    private final ObjectMapper objectMapper;

    public JwtTokenService(
            @Value("${sordian.auth.jwt-secret:sordian-dev-jwt-secret-change-in-production}") String jwtSecret,
            ObjectMapper objectMapper) {
        this.jwtSecret = jwtSecret;
        this.objectMapper = objectMapper;
    }

    public String issueToken(User user) {
        long now = Instant.now().getEpochSecond();
        long exp = now + 86400; // 24 hours
        String payload = String.format(
                "{\"sub\":\"%s\",\"email\":\"%s\",\"provider\":\"%s\",\"iat\":%d,\"exp\":%d}",
                user.getId(), user.getEmail(), user.getAuthProvider(), now, exp);

        String signingInput = B64_URL.encodeToString(HEADER.getBytes(StandardCharsets.UTF_8))
                + "."
                + B64_URL.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String sig = B64_URL.encodeToString(hmacSha256(signingInput));
        return signingInput + "." + sig;
    }

    public UUID verifyAndGetUserId(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Missing JWT token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid JWT format");
        }
        String signingInput = parts[0] + "." + parts[1];
        byte[] expectedSig = hmacSha256(signingInput);
        byte[] actualSig = B64_URL_DEC.decode(parts[2]);
        if (!MessageDigest.isEqual(expectedSig, actualSig)) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }
        try {
            JsonNode payload = objectMapper.readTree(B64_URL_DEC.decode(parts[1]));
            long exp = payload.get("exp").asLong();
            if (Instant.now().getEpochSecond() > exp) {
                throw new IllegalArgumentException("JWT expired");
            }
            return UUID.fromString(payload.get("sub").asText());
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse JWT payload", e);
        }
    }

    private byte[] hmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute JWT HMAC", e);
        }
    }
}
