# Step 6.2: Permission Drift Detection Job

## Overview
Scheduled background job (`@Scheduled`, default every 15 minutes via `sordian.drift.check-interval-ms`) that queries GitHub's repository collaborators API to detect direct `admin`, `maintain`, or `push` access bypassing Sordian.

## Components
- **`PermissionDriftDetectorService`** (`com.infornics.sordian.modules.audit.services.PermissionDriftDetectorService`):
  - `scanAllRepositories()`: Iterates active enrolled repositories.
  - `checkRepositoryDrift(...)`: Calls `GET /repos/{owner}/{repo}/collaborators` and records a `PERMISSION_DRIFT_DETECTED` audit event if any collaborator has direct write/admin permissions.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.audit.services.PermissionDriftDetectorServiceTest" --rerun-tasks
```
