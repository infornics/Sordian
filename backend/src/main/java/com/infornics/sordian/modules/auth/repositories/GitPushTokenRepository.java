package com.infornics.sordian.modules.auth.repositories;

import com.infornics.sordian.modules.auth.models.GitPushToken;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitPushTokenRepository extends JpaRepository<GitPushToken, UUID> {

    Optional<GitPushToken> findByTokenHash(String tokenHash);
}
