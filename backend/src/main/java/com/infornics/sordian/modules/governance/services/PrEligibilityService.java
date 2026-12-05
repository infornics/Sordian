package com.infornics.sordian.modules.governance.services;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PrEligibilityResult;
import com.infornics.sordian.modules.governance.models.PrReviewDto;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Evaluates Pull Request merge eligibility against {@link RepositoryPolicy}
 * by fetching GitHub PR reviews and filtering out author, stale, and superseded reviews.
 */
@Service
public class PrEligibilityService {

    private static final Set<String> DECISION_STATES = Set.of("APPROVED", "CHANGES_REQUESTED", "DISMISSED");

    private final GitHubAppProperties properties;
    private final InstallationTokenBroker tokenBroker;
    private final RestClient restClient;

    @Autowired
    public PrEligibilityService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            RestClient.Builder restClientBuilder) {
        this(properties, tokenBroker, restClientBuilder.build());
    }

    PrEligibilityService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            RestClient restClient) {
        this.properties = properties;
        this.tokenBroker = tokenBroker;
        this.restClient = restClient;
    }

    public PrEligibilityResult fetchAndEvaluate(
            long installationId,
            String owner,
            String repo,
            int pullNumber,
            String prAuthorLogin,
            String prHeadSha,
            RepositoryPolicy policy) {

        String token = tokenBroker.getInstallationToken(installationId);
        String url = properties.getApiBaseUrl()
                + "/repos/" + owner + "/" + repo + "/pulls/" + pullNumber + "/reviews";

        GitHubReviewResponse[] rawReviews = restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .retrieve()
                .body(GitHubReviewResponse[].class);

        List<PrReviewDto> reviews = rawReviews == null ? List.of() : Arrays.stream(rawReviews)
                .map(r -> PrReviewDto.builder()
                        .reviewerLogin(r.user() != null ? r.user().login() : null)
                        .state(r.state())
                        .commitId(r.commitId())
                        .submittedAt(r.submittedAt() != null ? Instant.parse(r.submittedAt()) : null)
                        .build())
                .toList();

        return evaluateReviews(reviews, prAuthorLogin, prHeadSha, policy);
    }

    public PrEligibilityResult evaluateReviews(
            List<PrReviewDto> reviews,
            String prAuthorLogin,
            String prHeadSha,
            RepositoryPolicy policy) {

        int required = policy != null && policy.getMinApprovals() != null ? policy.getMinApprovals() : 1;
        boolean allowAuthor = policy != null && policy.isAllowAuthorApproval();

        Map<String, PrReviewDto> latestByReviewer = new LinkedHashMap<>();
        if (reviews != null) {
            for (PrReviewDto review : reviews) {
                if (review.getReviewerLogin() == null || !DECISION_STATES.contains(review.getState())) {
                    continue;
                }
                if (!allowAuthor && review.getReviewerLogin().equalsIgnoreCase(prAuthorLogin)) {
                    continue;
                }
                latestByReviewer.put(review.getReviewerLogin().toLowerCase(), review);
            }
        }

        boolean hasChangesRequested = latestByReviewer.values().stream()
                .anyMatch(r -> "CHANGES_REQUESTED".equals(r.getState()));

        int validApprovals = (int) latestByReviewer.values().stream()
                .filter(r -> "APPROVED".equals(r.getState()))
                .filter(r -> prHeadSha != null && prHeadSha.equals(r.getCommitId()))
                .count();

        if (hasChangesRequested) {
            return PrEligibilityResult.builder()
                    .eligible(false)
                    .validApprovals(validApprovals)
                    .requiredApprovals(required)
                    .hasChangesRequested(true)
                    .reason("Pull request has outstanding requested changes.")
                    .build();
        }

        boolean eligible = validApprovals >= required;
        String reason = eligible
                ? "Pull request meets approval requirements."
                : String.format("Insufficient valid approvals: %d of %d required.", validApprovals, required);

        return PrEligibilityResult.builder()
                .eligible(eligible)
                .validApprovals(validApprovals)
                .requiredApprovals(required)
                .hasChangesRequested(false)
                .reason(reason)
                .build();
    }

    private record GitHubReviewResponse(
            GitHubUser user,
            String state,
            @JsonProperty("commit_id") String commitId,
            @JsonProperty("submitted_at") String submittedAt) {}

    private record GitHubUser(String login) {}
}
