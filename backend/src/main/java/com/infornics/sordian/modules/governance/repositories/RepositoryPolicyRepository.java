package com.infornics.sordian.modules.governance.repositories;

import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryPolicyRepository extends JpaRepository<RepositoryPolicy, UUID> {
    Optional<RepositoryPolicy> findFirstByRepositoryIdOrderByVersionDesc(UUID repositoryId);
}
