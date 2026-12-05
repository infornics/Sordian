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
@Table(name = "push_attempts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushAttempt {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repository_id", nullable = false)
    private Repository repository;

    @Column(name = "pusher_id", nullable = false, length = 100)
    private String pusherId;

    @Column(name = "ref_name", nullable = false, length = 255)
    private String refName;

    @Column(name = "old_oid", nullable = false, length = 40)
    private String oldOid;

    @Column(name = "new_oid", nullable = false, length = 40)
    private String newOid;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Builder.Default
    @Column(name = "duration_ms", nullable = false)
    private Long durationMs = 0L;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
