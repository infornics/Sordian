package com.infornics.sordian.modules.audit.services;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.Repository;
import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

/**
 * Periodically checks GitHub repository collaborators to detect direct write/admin
 * permissions that bypass Sordian governance.
 */
@Slf4j
@Service
public class PermissionDriftDetectorService {

    private final GitHubAppProperties properties;
    private final InstallationTokenBroker tokenBroker;
    private final GitRepositoryRepository gitRepositoryRepository;
    private final AuditEventService auditEventService;
    private final RestClient restClient;

    @Autowired
    public PermissionDriftDetectorService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            GitRepositoryRepository gitRepositoryRepository,
            AuditEventService auditEventService,
            RestClient.Builder restClientBuilder) {
        this(properties, tokenBroker, gitRepositoryRepository, auditEventService, restClientBuilder.build());
    }

    PermissionDriftDetectorService(
            GitHubAppProperties properties,
            InstallationTokenBroker tokenBroker,
            GitRepositoryRepository gitRepositoryRepository,
            AuditEventService auditEventService,
            RestClient restClient) {
        this.properties = properties;
        this.tokenBroker = tokenBroker;
        this.gitRepositoryRepository = gitRepositoryRepository;
        this.auditEventService = auditEventService;
        this.restClient = restClient;
    }

    @Transactional(readOnly = true)
    @Scheduled(fixedRateString = "${sordian.drift.check-interval-ms:900000}")
    public void scanAllRepositories() {
        List<Repository> repos = gitRepositoryRepository.findAll();
        for (Repository repo : repos) {
            if (!repo.isActive() || repo.getOrganization().getGithubInstallationId() == null) {
                continue;
            }
            try {
                checkRepositoryDrift(
                        repo.getOrganization().getGithubInstallationId(),
                        repo.getOrganization().getSlug(),
                        repo.getName(),
                        repo.getId());
            } catch (Exception e) {
                log.warn("Drift check failed for {}/{}: {}",
                        repo.getOrganization().getSlug(), repo.getName(), e.getMessage());
            }
        }
    }

    public DriftCheckResult checkRepositoryDrift(
            long installationId,
            String owner,
            String repo,
            UUID repositoryId) {

        String token = tokenBroker.getInstallationToken(installationId);
        String url = properties.getApiBaseUrl() + "/repos/" + owner + "/" + repo + "/collaborators";

        GitHubCollaborator[] collaborators = restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .retrieve()
                .body(GitHubCollaborator[].class);

        List<String> driftedUsers = collaborators == null ? List.of() : Arrays.stream(collaborators)
                .filter(c -> c.permissions() != null
                        && (c.permissions().admin() || c.permissions().maintain() || c.permissions().push()))
                .map(GitHubCollaborator::login)
                .toList();

        boolean driftDetected = !driftedUsers.isEmpty();
        if (driftDetected) {
            log.warn("Permission drift detected for {}/{}: direct write/admin access for {}",
                    owner, repo, driftedUsers);
            auditEventService.record(
                    UUID.randomUUID().toString(),
                    "drift-detector",
                    "PERMISSION_DRIFT_DETECTED",
                    repositoryId,
                    "{\"driftedUsers\":" + driftedUsers + "}",
                    null);
        }

        return DriftCheckResult.builder()
                .driftDetected(driftDetected)
                .driftedUsers(driftedUsers)
                .build();
    }

    @Value
    @Builder
    public static class DriftCheckResult {
        boolean driftDetected;
        List<String> driftedUsers;
    }

    private record GitHubCollaborator(
            String login,
            @JsonProperty("permissions") GitHubPermissions permissions) {}

    private record GitHubPermissions(boolean admin, boolean maintain, boolean push) {}
}
