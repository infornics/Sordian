package com.infornics.sordian.modules.governance.services;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import lombok.Builder;
import lombok.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Performs an anti-TOCTOU pre-merge check by re-querying the PR head SHA from GitHub
 * immediately before issuing a merge call.
 */
@Service
public class PrPreMergeCheckService {

    private final GitHubAppProperties properties;
    private final InstallationTokenBroker tokenBroker;
    private final RestClient restClient;

    @Autowired
    public PrPreMergeCheckService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            RestClient.Builder restClientBuilder) {
        this(properties, tokenBroker, restClientBuilder.build());
    }

    PrPreMergeCheckService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            RestClient restClient) {
        this.properties = properties;
        this.tokenBroker = tokenBroker;
        this.restClient = restClient;
    }

    public PreMergeCheckResult verifyHeadShaUnchanged(
            long installationId,
            String owner,
            String repo,
            int pullNumber,
            String expectedHeadSha) {

        String token = tokenBroker.getInstallationToken(installationId);
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo + "/pulls/" + pullNumber;

        GitHubPullResponse response = restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .retrieve()
                .body(GitHubPullResponse.class);

        String actualSha = response != null && response.head() != null ? response.head().sha() : null;
        if (expectedHeadSha != null && expectedHeadSha.equals(actualSha)) {
            return PreMergeCheckResult.builder()
                    .safeToMerge(true)
                    .actualHeadSha(actualSha)
                    .reason("PR head SHA verified unchanged.")
                    .build();
        }

        return PreMergeCheckResult.builder()
                .safeToMerge(false)
                .actualHeadSha(actualSha)
                .reason(String.format(
                        "PR head SHA changed from %s to %s. Merge aborted; re-evaluation required.",
                        expectedHeadSha, actualSha))
                .build();
    }

    @Value
    @Builder
    public static class PreMergeCheckResult {
        boolean safeToMerge;
        String actualHeadSha;
        String reason;
    }

    private record GitHubPullResponse(@JsonProperty("head") GitHubHead head) {}

    private record GitHubHead(String sha) {}
}
