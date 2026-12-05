# Step 4.3: Failure & Ambiguous Outcome Reconciler

## Overview
Resolves `OUTCOME_UNKNOWN` push attempts by querying GitHub's Git Ref API (`GET /repos/{owner}/{repo}/git/ref/heads/{branch}`) to check whether the upstream branch actually received `<new-oid>`.

## Components
- **`PushOutcomeReconciler`** (`com.infornics.sordian.modules.git.services.PushOutcomeReconciler`):
  - Queries `GET {apiBaseUrl}/repos/{owner}/{repo}/git/ref/heads/{branch}` using an installation token from `InstallationTokenBroker`.
  - If `object.sha` matches `<new-oid>`: transitions `OUTCOME_UNKNOWN -> CONFIRMED`.
  - Otherwise (mismatch or `404`): transitions `OUTCOME_UNKNOWN -> FAILED_RETRYABLE` with an instruction for the developer to retry.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.git.services.PushOutcomeReconcilerTest" --rerun-tasks
```
