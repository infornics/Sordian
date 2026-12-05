package com.infornics.sordian.modules.governance.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "repository_policies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepositoryPolicy {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;

    @Builder.Default
    @Column(nullable = false)
    private Integer version = 1;

    @Builder.Default
    @Column(name = "protected_branch_patterns", nullable = false, length = 500)
    private String protectedBranchPatterns = "main,master,release/*";

    @Builder.Default
    @Column(name = "min_approvals", nullable = false)
    private Integer minApprovals = 1;

    @Builder.Default
    @Column(name = "allow_author_approval", nullable = false)
    private boolean allowAuthorApproval = false;

    @Builder.Default
    @Column(name = "enforce_linear_history", nullable = false)
    private boolean enforceLinearHistory = true;

    @Builder.Default
    @Column(name = "allow_branch_deletion", nullable = false)
    private boolean allowBranchDeletion = false;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Builder.Default
    @Column(name = "created_by", nullable = false, length = 100)
    private String createdBy = "system";
}
