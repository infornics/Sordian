package com.infornics.sordian.modules.governance.repositories;

import com.infornics.sordian.modules.governance.models.PushAttempt;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PushAttemptRepository extends JpaRepository<PushAttempt, UUID> {
    List<PushAttempt> findByRepositoryIdOrderByCreatedAtDesc(UUID repositoryId);
}
