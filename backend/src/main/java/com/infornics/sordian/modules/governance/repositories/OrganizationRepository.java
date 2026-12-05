package com.infornics.sordian.modules.governance.repositories;

import com.infornics.sordian.modules.governance.models.Organization;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    Optional<Organization> findBySlug(String slug);
    Optional<Organization> findByGithubInstallationId(Long githubInstallationId);
}
