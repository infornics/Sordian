# Step 5.3: Authorized Merge Executor

## Overview
Executes controlled Pull Request merges via GitHub's REST API (`PUT /repos/{owner}/{repo}/pulls/{pull_number}/merge`) using Sordian's GitHub App installation token, only after passing both `PrEligibilityService` (Step 5.1) and `PrPreMergeCheckService` (Step 5.2).

## Components
- **`PrMergeExecutorService`** (`com.infornics.sordian.modules.governance.services.PrMergeExecutorService`):
  - Runs eligibility check -> anti-TOCTOU head SHA check -> `PUT /repos/{owner}/{repo}/pulls/{pull_number}/merge`.
  - Logs the resulting `mergeCommitSha`.
- **`PrMergeController`** (`com.infornics.sordian.modules.governance.controllers.PrMergeController`):
  - Exposes `POST /api/v1/repos/{owner}/{repo}/pulls/{pullNumber}/merge`.
  - Returns `200 OK` on merge success or `409 Conflict` if blocked by eligibility or anti-TOCTOU checks.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.services.PrMergeExecutorServiceTest" --rerun-tasks
```
