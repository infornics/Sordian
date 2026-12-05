-- ==============================================================================
-- V3__audit_events.sql
-- Immutable append-only audit event log
-- ==============================================================================

CREATE TABLE audit_events (
    id UUID PRIMARY KEY,
    correlation_id VARCHAR(100) NOT NULL,
    actor VARCHAR(150) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    repository_id UUID,
    payload TEXT NOT NULL,
    ip_address VARCHAR(64),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_events_correlation_id ON audit_events(correlation_id);
CREATE INDEX idx_audit_events_repository_id ON audit_events(repository_id);
CREATE INDEX idx_audit_events_created_at ON audit_events(created_at);
