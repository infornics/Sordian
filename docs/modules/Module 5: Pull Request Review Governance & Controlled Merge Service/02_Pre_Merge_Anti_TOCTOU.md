# Step 5.2: Pre-Merge Double Check (Anti-TOCTOU)

## Overview
Prevents Time-of-Check to Time-of-Use (TOCTOU) race conditions where new commits are pushed to a Pull Request after approval evaluation but before merge execution.

## Component
- **`PrPreMergeCheckService`** (`com.infornics.sordian.modules.governance.services.PrPreMergeCheckService`):
  - Queries `GET {apiBaseUrl}/repos/{owner}/{repo}/pulls/{pull_number}` via `InstallationTokenBroker`.
  - Compares `head.sha` against `expectedHeadSha`.
  - Returns `safeToMerge = false` and aborts the merge if the SHA changed.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.services.PrPreMergeCheckServiceTest" --rerun-tasks
```
