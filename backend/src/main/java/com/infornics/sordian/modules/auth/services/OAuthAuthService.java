package com.infornics.sordian.modules.auth.services;

import com.infornics.sordian.modules.auth.models.User;
import com.infornics.sordian.modules.auth.repositories.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Enforces OAuth-only authentication with a strict single-provider-per-email policy.
 */
@Service
@RequiredArgsConstructor
public class OAuthAuthService {

    private final UserRepository userRepository;
    private final JwtTokenService jwtTokenService;

    @Transactional
    public AuthResult loginWithOAuthProfile(
            String provider,
            String providerUserId,
            String email,
            String name,
            String avatarUrl) {

        String normalizedProvider = provider.toUpperCase();
        if (!"GOOGLE".equals(normalizedProvider) && !"GITHUB".equals(normalizedProvider)) {
            throw new IllegalArgumentException("Unsupported OAuth provider: " + provider);
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .map(existing -> {
                    if (!existing.getAuthProvider().equalsIgnoreCase(normalizedProvider)) {
                        throw new OAuthProviderConflictException(
                                "An account with this email already exists using "
                                        + existing.getAuthProvider()
                                        + ". Please sign in with "
                                        + existing.getAuthProvider()
                                        + ".");
                    }
                    existing.setName(name != null && !name.isBlank() ? name : existing.getName());
                    existing.setAvatarUrl(avatarUrl);
                    return userRepository.save(existing);
                })
                .orElseGet(() -> userRepository.save(User.builder()
                        .id(UUID.randomUUID())
                        .email(email.toLowerCase())
                        .name(name != null && !name.isBlank() ? name : email)
                        .avatarUrl(avatarUrl)
                        .authProvider(normalizedProvider)
                        .providerUserId(providerUserId)
                        .build()));

        String token = jwtTokenService.issueToken(user);
        return new AuthResult(token, user);
    }

    public record AuthResult(String token, User user) {}

    public static class OAuthProviderConflictException extends RuntimeException {
        public OAuthProviderConflictException(String message) {
            super(message);
        }
    }
}
