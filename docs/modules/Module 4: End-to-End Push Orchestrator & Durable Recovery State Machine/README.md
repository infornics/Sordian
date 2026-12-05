# Module 4: End-to-End Push Orchestrator & Durable Recovery State Machine

This module wires Git push transport to a durable PostgreSQL-backed state machine, handling upstream forwarding timeouts, ambiguous outcomes, and branch concurrency locks.

## Documentation Index

1. [01_Durable_State_Machine.md](./01_Durable_State_Machine.md) — `PushAttemptStatus` lifecycle and `PushStateMachineService`.
2. [02_Upstream_Forwarding_Worker.md](./02_Upstream_Forwarding_Worker.md) — `UpstreamForwardingWorker` with 30s timeout bounds and state machine updates.
3. [03_Failure_Reconciler.md](./03_Failure_Reconciler.md) — `PushOutcomeReconciler` for resolving `OUTCOME_UNKNOWN` via GitHub's Git Ref API.
4. [04_Concurrency_Lock_Manager.md](./04_Concurrency_Lock_Manager.md) — `RefConcurrencyLockManager` with `SELECT ... FOR UPDATE` row-level locking.
