package com.infornics.sordian.modules.auth.services;

import com.infornics.sordian.modules.auth.models.GitPushToken;
import com.infornics.sordian.modules.auth.repositories.GitPushTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Issues and verifies per-developer {@code srd_...} Git push tokens (stored as SHA-256 hashes).
 */
@Service
@RequiredArgsConstructor
public class GitPushTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final GitPushTokenRepository tokenRepository;

    @Transactional
    public String issueToken(UUID userId, String name) {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        String rawToken = "srd_" + HexFormat.of().formatHex(bytes);

        tokenRepository.save(GitPushToken.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .name(name != null && !name.isBlank() ? name : "default")
                .tokenPrefix(rawToken.substring(0, 12))
                .tokenHash(sha256Hex(rawToken))
                .build());

        return rawToken;
    }

    @Transactional
    public Optional<UUID> verifyAndTouch(String rawToken) {
        if (rawToken == null || !rawToken.startsWith("srd_")) {
            return Optional.empty();
        }
        return tokenRepository.findByTokenHash(sha256Hex(rawToken))
                .map(token -> {
                    token.setLastUsedAt(Instant.now());
                    tokenRepository.save(token);
                    return token.getUserId();
                });
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to hash Git push token", e);
        }
    }
}
