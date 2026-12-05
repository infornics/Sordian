package com.infornics.sordian.modules.governance.controllers;

import com.infornics.sordian.modules.governance.models.Organization;
import com.infornics.sordian.modules.governance.models.PushAttempt;
import com.infornics.sordian.modules.governance.models.Repository;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
import com.infornics.sordian.modules.governance.repositories.OrganizationRepository;
import com.infornics.sordian.modules.governance.repositories.PushAttemptRepository;
import com.infornics.sordian.modules.governance.repositories.RepositoryPolicyRepository;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GovernanceDashboardController {

    private final OrganizationRepository organizationRepository;
    private final GitRepositoryRepository gitRepositoryRepository;
    private final RepositoryPolicyRepository repositoryPolicyRepository;
    private final PushAttemptRepository pushAttemptRepository;

    @PostMapping("/repositories")
    public RepositoryDto enrollRepository(@RequestBody EnrollRepositoryRequest request) {
        Organization org = organizationRepository.findBySlug(request.getOrg())
                .orElseGet(() -> organizationRepository.save(Organization.builder()
                        .id(UUID.randomUUID())
                        .slug(request.getOrg())
                        .name(request.getOrg())
                        .githubInstallationId(request.getGithubInstallationId())
                        .build()));

        Repository repo = gitRepositoryRepository.save(Repository.builder()
                .id(UUID.randomUUID())
                .organization(org)
                .githubRepoId(request.getGithubRepoId() != null ? request.getGithubRepoId() : System.currentTimeMillis())
                .name(request.getName())
                .defaultBranch(request.getDefaultBranch() != null && !request.getDefaultBranch().isBlank()
                        ? request.getDefaultBranch() : "main")
                .isActive(true)
                .build());

        return RepositoryDto.builder()
                .id(repo.getId().toString())
                .org(org.getSlug())
                .name(repo.getName())
                .defaultBranch(repo.getDefaultBranch())
                .isActive(repo.isActive())
                .driftDetected(false)
                .build();
    }

    @Transactional(readOnly = true)
    @GetMapping("/repositories")
    public List<RepositoryDto> listRepositories() {
        return gitRepositoryRepository.findAll().stream()
                .map(r -> RepositoryDto.builder()
                        .id(r.getId().toString())
                        .org(r.getOrganization().getSlug())
                        .name(r.getName())
                        .defaultBranch(r.getDefaultBranch())
                        .isActive(r.isActive())
                        .driftDetected(false)
                        .build())
                .toList();
    }

    @GetMapping("/repositories/{repoId}/policy")
    public ResponseEntity<PolicyDto> getPolicy(@PathVariable UUID repoId) {
        return repositoryPolicyRepository.findFirstByRepositoryIdOrderByVersionDesc(repoId)
                .map(p -> ResponseEntity.ok(toPolicyDto(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/repositories/{repoId}/policy")
    public ResponseEntity<PolicyDto> updatePolicy(
            @PathVariable UUID repoId,
            @RequestBody PolicyUpdateRequest request) {

        Repository repo = gitRepositoryRepository.findById(repoId).orElse(null);
        if (repo == null) {
            return ResponseEntity.notFound().build();
        }

        int nextVersion = repositoryPolicyRepository.findFirstByRepositoryIdOrderByVersionDesc(repoId)
                .map(p -> p.getVersion() + 1)
                .orElse(1);

        RepositoryPolicy saved = repositoryPolicyRepository.save(RepositoryPolicy.builder()
                .id(UUID.randomUUID())
                .repository(repo)
                .version(nextVersion)
                .protectedBranchPatterns(request.getProtectedBranchPatterns())
                .minApprovals(request.getMinApprovals())
                .allowAuthorApproval(request.isAllowAuthorApproval())
                .enforceLinearHistory(request.isEnforceLinearHistory())
                .allowBranchDeletion(request.isAllowBranchDeletion())
                .createdBy("dashboard")
                .build());

        return ResponseEntity.ok(toPolicyDto(saved));
    }

    @Transactional(readOnly = true)
    @GetMapping("/audit-logs")
    public List<AuditLogDto> listAuditLogs() {
        return pushAttemptRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(a -> AuditLogDto.builder()
                        .id(a.getId().toString())
                        .correlationId(a.getId().toString().substring(0, 8))
                        .actor(a.getPusherId())
                        .repository(a.getRepository().getOrganization().getSlug() + "/" + a.getRepository().getName())
                        .refName(a.getRefName())
                        .oldOid(a.getOldOid())
                        .newOid(a.getNewOid())
                        .decision(mapDecision(a))
                        .reason(a.getRejectionReason() != null ? a.getRejectionReason() : a.getStatus())
                        .createdAt(a.getCreatedAt().toString())
                        .build())
                .toList();
    }

    private String mapDecision(PushAttempt attempt) {
        return switch (attempt.getStatus()) {
            case "REJECTED", "FAILED_RETRYABLE" -> "REJECTED";
            case "OUTCOME_UNKNOWN" -> "RECONCILED";
            default -> "ACCEPTED";
        };
    }

    private PolicyDto toPolicyDto(RepositoryPolicy p) {
        return PolicyDto.builder()
                .protectedBranchPatterns(p.getProtectedBranchPatterns())
                .minApprovals(p.getMinApprovals())
                .allowAuthorApproval(p.isAllowAuthorApproval())
                .enforceLinearHistory(p.isEnforceLinearHistory())
                .allowBranchDeletion(p.isAllowBranchDeletion())
                .build();
    }

    @Data
    public static class EnrollRepositoryRequest {
        private String org;
        private String name;
        private Long githubRepoId;
        private Long githubInstallationId;
        private String defaultBranch;
    }

    @Value
    @Builder
    public static class RepositoryDto {
        String id;
        String org;
        String name;
        String defaultBranch;
        boolean isActive;
        boolean driftDetected;
    }

    @Value
    @Builder
    public static class PolicyDto {
        String protectedBranchPatterns;
        int minApprovals;
        boolean allowAuthorApproval;
        boolean enforceLinearHistory;
        boolean allowBranchDeletion;
    }

    @Data
    public static class PolicyUpdateRequest {
        private String protectedBranchPatterns;
        private int minApprovals;
        private boolean allowAuthorApproval;
        private boolean enforceLinearHistory;
        private boolean allowBranchDeletion;
    }

    @Value
    @Builder
    public static class AuditLogDto {
        String id;
        String correlationId;
        String actor;
        String repository;
        String refName;
        String oldOid;
        String newOid;
        String decision;
        String reason;
        String createdAt;
    }
}
