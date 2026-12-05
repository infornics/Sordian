package com.infornics.sordian.modules.github.services;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Brokers and caches short-lived GitHub App installation access tokens in memory,
 * refreshing them 5 minutes (configurable) before expiration.
 */
@Service
public class InstallationTokenBroker {

    private final GitHubAppProperties properties;
    private final GitHubJwtGenerator jwtGenerator;
    private final RestClient restClient;
    private final Clock clock;
    private final ConcurrentHashMap<Long, CachedToken> tokenCache = new ConcurrentHashMap<>();

    @Autowired
    public InstallationTokenBroker(
            GitHubAppProperties properties,
            GitHubJwtGenerator jwtGenerator,
            RestClient.Builder restClientBuilder) {
        this(properties, jwtGenerator, restClientBuilder.build(), Clock.systemUTC());
    }

    InstallationTokenBroker(
            GitHubAppProperties properties,
            GitHubJwtGenerator jwtGenerator,
            RestClient restClient,
            Clock clock) {
        this.properties = properties;
        this.jwtGenerator = jwtGenerator;
        this.restClient = restClient;
        this.clock = clock;
    }

    /**
     * Returns a valid installation access token for the given GitHub installation ID,
     * serving from cache unless within the refresh buffer window.
     */
    public String getInstallationToken(long installationId) {
        Instant now = clock.instant();
        CachedToken cached = tokenCache.get(installationId);
        if (cached != null && now.isBefore(cached.expiresAt().minusSeconds(properties.getTokenRefreshBufferSeconds()))) {
            return cached.token();
        }

        CachedToken refreshed = tokenCache.compute(installationId, (id, existing) -> {
            Instant current = clock.instant();
            if (existing != null && current.isBefore(existing.expiresAt().minusSeconds(properties.getTokenRefreshBufferSeconds()))) {
                return existing;
            }
            return fetchNewInstallationToken(id);
        });
        return refreshed.token();
    }

    private CachedToken fetchNewInstallationToken(long installationId) {
        String jwt = jwtGenerator.generateJwt(properties.getAppId(), properties.getPrivateKeyPem());
        String url = properties.getApiBaseUrl() + "/app/installations/" + installationId + "/access_tokens";

        InstallationTokenResponse response = restClient.post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .retrieve()
                .body(InstallationTokenResponse.class);

        if (response == null || response.token() == null || response.expiresAt() == null) {
            throw new IllegalStateException("GitHub API returned an empty installation token response");
        }
        return new CachedToken(response.token(), Instant.parse(response.expiresAt()));
    }

    private record CachedToken(String token, Instant expiresAt) {}

    private record InstallationTokenResponse(
            String token,
            @JsonProperty("expires_at") String expiresAt) {}
}
