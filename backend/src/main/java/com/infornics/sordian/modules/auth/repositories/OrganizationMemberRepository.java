package com.infornics.sordian.modules.auth.repositories;

import com.infornics.sordian.modules.auth.models.OrganizationMember;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, UUID> {

    List<OrganizationMember> findByUserId(UUID userId);
}
