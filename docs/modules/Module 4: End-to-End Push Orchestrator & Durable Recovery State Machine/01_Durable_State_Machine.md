# Step 4.1: Durable State Machine Implementation

## Overview
Tracks every Git push attempt durably in PostgreSQL (`push_attempts`) with strict state transition validation before and after upstream forwarding.

## State Lifecycle
- `RECEIVED` -> `VALIDATING` or `REJECTED`
- `VALIDATING` -> `REJECTED` or `FORWARDING`
- `FORWARDING` -> `CONFIRMED`, `OUTCOME_UNKNOWN`, or `FAILED_RETRYABLE`
- `OUTCOME_UNKNOWN` -> `CONFIRMED` or `FAILED_RETRYABLE`
- Terminal states: `REJECTED`, `CONFIRMED`, `FAILED_RETRYABLE`

## Components
- **`PushAttemptStatus`** (`com.infornics.sordian.modules.governance.models.PushAttemptStatus`): Enum defining valid transitions (`canTransitionTo`) and terminal states (`isTerminal`).
- **`PushStateMachineService`** (`com.infornics.sordian.modules.governance.services.PushStateMachineService`):
  - `recordReceived(Repository, String pusherId, RefUpdateRequest)`: Persists a new `PushAttempt` in `RECEIVED` state.
  - `transition(UUID attemptId, PushAttemptStatus targetStatus, String rejectionReason, long durationMs)`: Validates and persists state transitions.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.services.PushStateMachineServiceTest" --rerun-tasks
```
