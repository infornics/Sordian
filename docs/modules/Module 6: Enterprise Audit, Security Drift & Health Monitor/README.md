# Module 6: Enterprise Audit, Security Drift & Health Monitor

This module provides immutable append-only audit logging with secret scrubbing, GitHub permission drift detection, and quarantine disk garbage collection.

## Documentation Index

1. [01_Audit_Event_Bus.md](./01_Audit_Event_Bus.md) — `audit_events` schema (`V3__audit_events.sql`) and `AuditEventService` secret scrubbing.
2. [02_Permission_Drift_Detection.md](./02_Permission_Drift_Detection.md) — Scheduled GitHub collaborator permission drift detection.
3. [03_Quarantine_GC_Sweeper.md](./03_Quarantine_GC_Sweeper.md) — Scheduled quarantine directory cleanup and disk quota monitoring.
