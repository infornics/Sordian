-- ==============================================================================
-- V2__webhook_deliveries.sql
-- Idempotent webhook delivery tracking for GitHub App events
-- ==============================================================================

CREATE TABLE webhook_deliveries (
    id UUID PRIMARY KEY,
    delivery_id VARCHAR(100) NOT NULL UNIQUE,
    event_type VARCHAR(100) NOT NULL,
    action VARCHAR(100),
    status VARCHAR(50) NOT NULL,
    received_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_webhook_deliveries_delivery_id ON webhook_deliveries(delivery_id);
