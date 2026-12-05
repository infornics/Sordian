# Module 2: Core Domain Model, Persistence & Policy Engine

This module establishes the Flyway-migrated PostgreSQL schema, Spring Data JPA entities/repositories, and the pure deterministic policy evaluation engine (`PolicyEngine`) for Sordian's governance layer.

## Documentation Index

1. **Step 2.1 — PostgreSQL Schema & Flyway Migrations**: Implemented in `V1__initial_schema.sql` and `com.infornics.sordian.modules.governance.{models,repositories}`.
2. [02_Policy_Engine.md](./02_Policy_Engine.md) — Pure deterministic policy evaluator (`PolicyEngine`, `RefUpdateRequest`, `PolicyDecision`) and glob matching rules.
3. [03_Multi_Ref_Atomic_Handler.md](./03_Multi_Ref_Atomic_Handler.md) — Atomic multi-ref push evaluation (`BatchPolicyDecision`, `PolicyEngine.evaluatePushBatch`).
