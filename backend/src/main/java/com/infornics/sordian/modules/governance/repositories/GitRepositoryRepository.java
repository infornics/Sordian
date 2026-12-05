package com.infornics.sordian.modules.governance.repositories;

import com.infornics.sordian.modules.governance.models.Repository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

@org.springframework.stereotype.Repository
public interface GitRepositoryRepository extends JpaRepository<Repository, UUID> {
    Optional<Repository> findByOrganizationSlugAndName(String orgSlug, String name);
    Optional<Repository> findByGithubRepoId(Long githubRepoId);
}
