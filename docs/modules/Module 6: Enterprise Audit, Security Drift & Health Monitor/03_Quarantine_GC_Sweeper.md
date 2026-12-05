# Step 6.3: Quota & Garbage Collection Sweeper

## Overview
Scheduled background sweeper (`@Scheduled`, default every 15 minutes via `sordian.quarantine.gc-interval-ms`) that deletes temporary quarantine directories older than 1 hour and warns if disk usage exceeds 80%.

## Component
- **`QuarantineGcSweeperService`** (`com.infornics.sordian.modules.git.services.QuarantineGcSweeperService`):
  - Sweeps `sordian.quarantine.root` (default `/tmp/sordian-quarantine`).
  - Recursively deletes entries whose `lastModifiedTime` is older than 1 hour.
  - Checks `FileStore` usage and logs a warning if > 80% used.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.git.services.QuarantineGcSweeperServiceTest" --rerun-tasks
```
