# Step 6.1: Append-Only Audit Event Bus

## Overview
Persists immutable audit events to `audit_events` (`V3__audit_events.sql`) while automatically scrubbing secrets, private keys, GitHub tokens, and authorization headers.

## Components
- **Flyway Migration** (`V3__audit_events.sql`): Creates `audit_events` (`id`, `correlation_id`, `actor`, `event_type`, `repository_id`, `payload`, `ip_address`, `created_at`).
- **`AuditEvent` & `AuditEventRepository`**: JPA entity and repository.
- **`AuditEventService`**: `record(...)` and `scrubSecrets(...)` (redacts `Bearer` tokens, `ghp_`/`ghs_` tokens, PKCS#8/PKCS#1 private keys, and sensitive JSON fields).

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.audit.services.AuditEventServiceTest" --rerun-tasks
```
