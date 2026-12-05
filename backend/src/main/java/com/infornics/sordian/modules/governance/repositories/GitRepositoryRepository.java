package com.infornics.sordian.modules.governance.repositories;

import com.infornics.sordian.modules.governance.models.Repository;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@org.springframework.stereotype.Repository
public interface GitRepositoryRepository extends JpaRepository<Repository, UUID> {
    Optional<Repository> findByOrganizationSlugAndName(String orgSlug, String name);
    Optional<Repository> findByGithubRepoId(Long githubRepoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Repository r WHERE r.id = :id")
    Optional<Repository> findByIdForUpdate(@Param("id") UUID id);
}
