# Step 2.2: Pure Deterministic Policy Evaluator (`PolicyEngine`)

## Overview
`PolicyEngine` (`com.infornics.sordian.modules.governance.services.PolicyEngine`) is a stateless, side-effect-free Spring `@Component` that evaluates a single `RefUpdateRequest` against a `RepositoryPolicy` and returns a deterministic `PolicyDecision`.

## Components
- **`RefUpdateRequest`** (`com.infornics.sordian.modules.governance.models.RefUpdateRequest`): Immutable value object representing a proposed ref update (`oldOid`, `newOid`, `refName`, `fastForward`), with helpers `isDelete()`, `isCreate()`, `isBranch()`, `isTag()`, and `getBranchName()`.
- **`PolicyDecision`** (`com.infornics.sordian.modules.governance.models.PolicyDecision`): Immutable result (`allowed`, `reason`, `matchedPattern`) with `allow()` and `reject(reason, matchedPattern)` factories.
- **`PolicyEngine`** (`com.infornics.sordian.modules.governance.services.PolicyEngine`): Evaluates rules in order:
  1. **Null/blank guards**: Rejects missing policy, request, or `refName`.
  2. **Protected branch patterns** (branches only): Splits `protectedBranchPatterns` by `,`, trims whitespace, and matches glob patterns (`*` single-segment, `**` multi-segment, `?` single-char) against the branch name (or full `refs/heads/...` if the pattern includes it). Rejects with `"Direct pushes to protected branches are forbidden. Please submit a Pull Request."`
  3. **Branch deletion** (branches only): If `isDelete()` and `!policy.isAllowBranchDeletion()`, rejects with `"Branch deletion is forbidden by repository policy."`
  4. **Linear history**: If `policy.isEnforceLinearHistory()`, `!isCreate()`, `!isDelete()`, and `!isFastForward()`, rejects with `"Force pushes (non-fast-forward updates) are forbidden by repository policy."`

## Verification
Run the unit test suite:
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.services.PolicyEngineTest"
```
