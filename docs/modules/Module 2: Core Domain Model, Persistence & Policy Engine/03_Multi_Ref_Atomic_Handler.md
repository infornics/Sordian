# Step 2.3: Multi-Ref Atomic Push Handler

## Overview
Enforces **PRD FR-18**: when a client pushes multiple refs in a single transaction (e.g., `git push origin branch1 branch2`), every ref is evaluated against the repository policy. If any single ref fails, the entire transaction is aborted before any ref is forwarded upstream.

## Components
- **`BatchPolicyDecision`** (`com.infornics.sordian.modules.governance.models.BatchPolicyDecision`):
  - `allowed`: `true` only if **all** refs in the batch pass.
  - `summaryReason`: Human-readable summary (e.g., `"Atomic push aborted: 1 of 3 ref(s) failed policy evaluation."`).
  - `results`: Ordered list of `RefPolicyResult` (`request`, `decision`) for every ref in the transaction.
  - `getRejectedResults()`: Convenience filter returning only the failing `RefPolicyResult` entries.
- **`PolicyEngine.evaluatePushBatch(RepositoryPolicy, List<RefUpdateRequest>)`**:
  - Evaluates all refs without short-circuiting so callers can report every failing ref in a single push response.
  - Rejects `null` or empty request lists.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.services.PolicyEngineTest" --rerun-tasks
```
