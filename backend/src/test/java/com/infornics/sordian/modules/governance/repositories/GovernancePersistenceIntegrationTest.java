package com.infornics.sordian.modules.governance.repositories;

import com.infornics.sordian.modules.governance.models.Organization;
import com.infornics.sordian.modules.governance.models.PushAttempt;
import com.infornics.sordian.modules.governance.models.Repository;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class GovernancePersistenceIntegrationTest {

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private GitRepositoryRepository gitRepositoryRepository;

    @Autowired
    private RepositoryPolicyRepository repositoryPolicyRepository;

    @Autowired
    private PushAttemptRepository pushAttemptRepository;

    @Test
    @DisplayName("Should successfully persist and query organizations, repositories, policies, and push audits")
    void shouldPersistAndRetrieveGovernanceEntities() {
        // 1. Create Organization
        UUID orgId = UUID.randomUUID();
        Organization org = Organization.builder()
                .id(orgId)
                .slug("rachit-bharadwaj")
                .name("Rachit Sandbox")
                .githubInstallationId(12345678L)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        organizationRepository.save(org);

        Optional<Organization> fetchedOrg = organizationRepository.findBySlug("rachit-bharadwaj");
        assertThat(fetchedOrg).isPresent();
        assertThat(fetchedOrg.get().getName()).isEqualTo("Rachit Sandbox");

        // 2. Create Repository
        UUID repoId = UUID.randomUUID();
        Repository repo = Repository.builder()
                .id(repoId)
                .organization(org)
                .githubRepoId(987654321L)
                .name("delete-later")
                .defaultBranch("main")
                .isActive(true)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        gitRepositoryRepository.save(repo);

        Optional<Repository> fetchedRepo = gitRepositoryRepository.findByOrganizationSlugAndName("rachit-bharadwaj", "delete-later");
        assertThat(fetchedRepo).isPresent();
        assertThat(fetchedRepo.get().getDefaultBranch()).isEqualTo("main");

        // 3. Create Policy
        UUID policyId = UUID.randomUUID();
        RepositoryPolicy policy = RepositoryPolicy.builder()
                .id(policyId)
                .repository(repo)
                .version(1)
                .protectedBranchPatterns("main,master,release/*")
                .minApprovals(2)
                .allowAuthorApproval(false)
                .enforceLinearHistory(true)
                .allowBranchDeletion(false)
                .createdAt(Instant.now())
                .createdBy("admin")
                .build();
        repositoryPolicyRepository.save(policy);

        Optional<RepositoryPolicy> latestPolicy = repositoryPolicyRepository.findFirstByRepositoryIdOrderByVersionDesc(repoId);
        assertThat(latestPolicy).isPresent();
        assertThat(latestPolicy.get().getMinApprovals()).isEqualTo(2);
        assertThat(latestPolicy.get().getProtectedBranchPatterns()).isEqualTo("main,master,release/*");

        // 4. Create Push Attempt Audit
        UUID auditId = UUID.randomUUID();
        PushAttempt pushAttempt = PushAttempt.builder()
                .id(auditId)
                .repository(repo)
                .pusherId("dev-user")
                .refName("refs/heads/main")
                .oldOid("1111111111111111111111111111111111111111")
                .newOid("2222222222222222222222222222222222222222")
                .status("REJECTED")
                .rejectionReason("Direct pushes to protected branches are forbidden")
                .durationMs(45L)
                .createdAt(Instant.now())
                .build();
        pushAttemptRepository.save(pushAttempt);

        var auditList = pushAttemptRepository.findByRepositoryIdOrderByCreatedAtDesc(repoId);
        assertThat(auditList).hasSize(1);
        assertThat(auditList.get(0).getStatus()).isEqualTo("REJECTED");
        assertThat(auditList.get(0).getRefName()).isEqualTo("refs/heads/main");
    }
}
