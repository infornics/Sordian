# Module 4: End-to-End Push Orchestrator & Durable Recovery State Machine

This module wires Git push transport to a durable PostgreSQL-backed state machine, handling upstream forwarding timeouts, ambiguous outcomes, and branch concurrency locks.

## Documentation Index

1. [01_Durable_State_Machine.md](./01_Durable_State_Machine.md) — `PushAttemptStatus` lifecycle and `PushStateMachineService`.
2. [02_Upstream_Forwarding_Worker.md](./02_Upstream_Forwarding_Worker.md) — `UpstreamForwardingWorker` with 30s timeout bounds and state machine updates.
3. **Step 4.3 — Failure & Ambiguous Outcome Reconciler**: *Pending*.
4. **Step 4.4 — Concurrency Lock Manager**: *Pending*.
