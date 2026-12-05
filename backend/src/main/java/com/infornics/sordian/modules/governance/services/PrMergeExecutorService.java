package com.infornics.sordian.modules.governance.services;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PrEligibilityResult;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import com.infornics.sordian.modules.governance.services.PrPreMergeCheckService.PreMergeCheckResult;
import java.util.Map;
import lombok.Builder;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Executes controlled Pull Request merges via GitHub's REST API after verifying
 * both review eligibility (Step 5.1) and anti-TOCTOU head SHA stability (Step 5.2).
 */
@Slf4j
@Service
public class PrMergeExecutorService {

    private final GitHubAppProperties properties;
    private final InstallationTokenBroker tokenBroker;
    private final PrEligibilityService eligibilityService;
    private final PrPreMergeCheckService preMergeCheckService;
    private final RestClient restClient;

    @Autowired
    public PrMergeExecutorService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            PrEligibilityService eligibilityService,
            PrPreMergeCheckService preMergeCheckService,
            RestClient.Builder restClientBuilder) {
        this(properties, tokenBroker, eligibilityService, preMergeCheckService, restClientBuilder.build());
    }

    PrMergeExecutorService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            PrEligibilityService eligibilityService,
            PrPreMergeCheckService preMergeCheckService,
            RestClient restClient) {
        this.properties = properties;
        this.tokenBroker = tokenBroker;
        this.eligibilityService = eligibilityService;
        this.preMergeCheckService = preMergeCheckService;
        this.restClient = restClient;
    }

    public PrMergeResult executeMerge(
            long installationId,
            String owner,
            String repo,
            int pullNumber,
            String expectedHeadSha,
            String prAuthorLogin,
            RepositoryPolicy policy,
            String mergeMethod) {

        PrEligibilityResult eligibility = eligibilityService.fetchAndEvaluate(
                installationId, owner, repo, pullNumber, prAuthorLogin, expectedHeadSha, policy);
        if (!eligibility.isEligible()) {
            log.warn("PR merge blocked by eligibility check ({}/{}#{}: {})",
                    owner, repo, pullNumber, eligibility.getReason());
            return PrMergeResult.builder()
                    .merged(false)
                    .message(eligibility.getReason())
                    .build();
        }

        PreMergeCheckResult preMerge = preMergeCheckService.verifyHeadShaUnchanged(
                installationId, owner, repo, pullNumber, expectedHeadSha);
        if (!preMerge.isSafeToMerge()) {
            log.warn("PR merge aborted by anti-TOCTOU check ({}/{}#{}: {})",
                    owner, repo, pullNumber, preMerge.getReason());
            return PrMergeResult.builder()
                    .merged(false)
                    .message(preMerge.getReason())
                    .build();
        }

        String token = tokenBroker.getInstallationToken(installationId);
        String url = properties.getApiBaseUrl()
                + "/repos/" + owner + "/" + repo + "/pulls/" + pullNumber + "/merge";
        String method = mergeMethod != null && !mergeMethod.isBlank() ? mergeMethod : "squash";

        GitHubMergeResponse response = restClient.put()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("sha", expectedHeadSha, "merge_method", method))
                .retrieve()
                .body(GitHubMergeResponse.class);

        String mergeSha = response != null ? response.sha() : null;
        boolean merged = response != null && response.merged();
        log.info("PR {}/{}#{} merge executed (merged={}, mergeSha={})", owner, repo, pullNumber, merged, mergeSha);

        return PrMergeResult.builder()
                .merged(merged)
                .mergeCommitSha(mergeSha)
                .message(response != null ? response.message() : "Merge completed")
                .build();
    }

    @Value
    @Builder
    public static class PrMergeResult {
        boolean merged;
        String mergeCommitSha;
        String message;
    }

    private record GitHubMergeResponse(
            @JsonProperty("sha") String sha,
            @JsonProperty("merged") boolean merged,
            @JsonProperty("message") String message) {}
}
