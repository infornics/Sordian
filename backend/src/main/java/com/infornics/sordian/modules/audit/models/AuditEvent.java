package com.infornics.sordian.modules.audit.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "audit_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    @Id
    private UUID id;

    @Column(name = "correlation_id", nullable = false, length = 100)
    private String correlationId;

    @Column(nullable = false, length = 150)
    private String actor;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "repository_id")
    private UUID repositoryId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
