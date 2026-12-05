package com.infornics.sordian.modules.git.services;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PushAttemptStatus;
import com.infornics.sordian.modules.governance.services.PushStateMachineService;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Reconciles {@link PushAttemptStatus#OUTCOME_UNKNOWN} pushes by querying GitHub's
 * Git Ref API to determine whether the upstream branch was updated.
 */
@Slf4j
@Service
public class PushOutcomeReconciler {

    public static final String RETRY_MESSAGE =
            "Upstream ref does not match expected commit. Please retry your push.";

    private final GitHubAppProperties properties;
    private final InstallationTokenBroker tokenBroker;
    private final PushStateMachineService stateMachineService;
    private final RestClient restClient;

    @Autowired
    public PushOutcomeReconciler(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            PushStateMachineService stateMachineService,
            RestClient.Builder restClientBuilder) {
        this(properties, tokenBroker, stateMachineService, restClientBuilder.build());
    }

    PushOutcomeReconciler(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            PushStateMachineService stateMachineService,
            RestClient restClient) {
        this.properties = properties;
        this.tokenBroker = tokenBroker;
        this.stateMachineService = stateMachineService;
        this.restClient = restClient;
    }

    public PushAttemptStatus reconcile(
            UUID attemptId,
            long installationId,
            String owner,
            String repo,
            String refName,
            String expectedNewOid) {

        String branch = refName != null && refName.startsWith("refs/heads/")
                ? refName.substring("refs/heads/".length())
                : refName;
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo + "/git/ref/heads/" + branch;

        try {
            String token = tokenBroker.getInstallationToken(installationId);
            GitRefResponse response = restClient.get()
                    .uri(url)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .retrieve()
                    .body(GitRefResponse.class);

            String upstreamSha = response != null && response.object() != null ? response.object().sha() : null;
            if (expectedNewOid != null && expectedNewOid.equals(upstreamSha)) {
                log.info("Reconciled OUTCOME_UNKNOWN -> CONFIRMED (attemptId={}, sha={})", attemptId, upstreamSha);
                stateMachineService.transition(attemptId, PushAttemptStatus.CONFIRMED, null, -1L);
                return PushAttemptStatus.CONFIRMED;
            }
        } catch (HttpClientErrorException.NotFound e) {
            log.info("Upstream branch not found during reconciliation (attemptId={}, branch={})", attemptId, branch);
        } catch (Exception e) {
            log.warn("Error querying upstream ref during reconciliation (attemptId={}): {}", attemptId, e.getMessage());
        }

        log.info("Reconciled OUTCOME_UNKNOWN -> FAILED_RETRYABLE (attemptId={})", attemptId);
        stateMachineService.transition(attemptId, PushAttemptStatus.FAILED_RETRYABLE, RETRY_MESSAGE, -1L);
        return PushAttemptStatus.FAILED_RETRYABLE;
    }

    private record GitRefResponse(@JsonProperty("object") GitRefObject object) {}

    private record GitRefObject(String sha) {}
}
