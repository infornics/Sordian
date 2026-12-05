package com.infornics.sordian.modules.git.services;

import com.infornics.sordian.modules.git.models.RefCommand;
import com.infornics.sordian.modules.git.models.UpstreamForwardResult;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PushAttemptStatus;
import com.infornics.sordian.modules.governance.services.PushStateMachineService;
import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Executes authenticated upstream Git pushes using short-lived GitHub App installation tokens,
 * enforcing a strict timeout bound and updating {@link PushStateMachineService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UpstreamForwardingWorker {

    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    private final InstallationTokenBroker tokenBroker;
    private final GitUpstreamForwarderService forwarderService;
    private final PushStateMachineService stateMachineService;

    public UpstreamForwardResult forwardWithTimeout(
            UUID attemptId,
            long installationId,
            File quarantineRepoDir,
            String org,
            String repo,
            List<RefCommand> commands,
            Duration timeout) {

        long startMs = System.currentTimeMillis();
        Duration effectiveTimeout = timeout != null ? timeout : DEFAULT_TIMEOUT;

        stateMachineService.transition(attemptId, PushAttemptStatus.FORWARDING, null, 0L);

        try {
            tokenBroker.getInstallationToken(installationId);

            UpstreamForwardResult result = CompletableFuture.supplyAsync(() -> {
                try {
                    return forwarderService.forwardRefs(quarantineRepoDir, org, repo, commands);
                } catch (Exception ex) {
                    throw new CompletionException(ex);
                }
            }).get(effectiveTimeout.toMillis(), TimeUnit.MILLISECONDS);

            long durationMs = System.currentTimeMillis() - startMs;
            if (result.isSuccess()) {
                stateMachineService.transition(attemptId, PushAttemptStatus.CONFIRMED, null, durationMs);
            } else {
                stateMachineService.transition(
                        attemptId, PushAttemptStatus.OUTCOME_UNKNOWN, result.getStandardError(), durationMs);
            }
            return result;
        } catch (TimeoutException e) {
            long durationMs = System.currentTimeMillis() - startMs;
            log.warn("Upstream push timed out after {}ms (attemptId={}, repo={}/{})",
                    effectiveTimeout.toMillis(), attemptId, org, repo);
            stateMachineService.transition(
                    attemptId, PushAttemptStatus.OUTCOME_UNKNOWN, "Upstream push timed out", durationMs);
            return UpstreamForwardResult.builder()
                    .success(false)
                    .exitCode(-1)
                    .standardError("Upstream push timed out after " + effectiveTimeout.toSeconds() + "s")
                    .build();
        } catch (Exception e) {
            long durationMs = System.currentTimeMillis() - startMs;
            log.error("Upstream push failed with ambiguous outcome (attemptId={}, repo={}/{})",
                    attemptId, org, repo, e);
            stateMachineService.transition(
                    attemptId, PushAttemptStatus.OUTCOME_UNKNOWN, e.getMessage(), durationMs);
            return UpstreamForwardResult.builder()
                    .success(false)
                    .exitCode(-1)
                    .standardError("Upstream push failed: " + e.getMessage())
                    .build();
        }
    }
}
