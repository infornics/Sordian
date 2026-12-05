# Step 4.2: Upstream Forwarding Worker

## Overview
Executes authenticated upstream Git pushes using short-lived GitHub App installation tokens (`InstallationTokenBroker`) while enforcing a configurable timeout bound (default 30 seconds) and updating `PushStateMachineService`.

## Components
- **`UpstreamForwardingWorker`** (`com.infornics.sordian.modules.git.services.UpstreamForwardingWorker`):
  - Transitions the `PushAttempt` to `FORWARDING` before initiating the push.
  - Fetches a fresh installation token via `InstallationTokenBroker`.
  - Runs `GitUpstreamForwarderService.forwardRefs(...)` asynchronously with a `CompletableFuture.get(timeout)` bound.
  - Transitions to `CONFIRMED` on success, or `OUTCOME_UNKNOWN` on timeout/failure.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.git.services.UpstreamForwardingWorkerTest" --rerun-tasks
```
