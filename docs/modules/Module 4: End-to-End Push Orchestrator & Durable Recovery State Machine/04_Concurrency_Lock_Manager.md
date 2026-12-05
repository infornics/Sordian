# Step 4.4: Concurrency Lock Manager

## Overview
Prevents race conditions when multiple clients push to the same repository branch concurrently.

## Components
- **`GitRepositoryRepository.findByIdForUpdate(UUID)`**: Acquires a `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`) row-level lock on the repository in PostgreSQL.
- **`RefConcurrencyLockManager`** (`com.infornics.sordian.modules.governance.services.RefConcurrencyLockManager`):
  - `withRefLock(UUID repositoryId, String refName, Supplier<T> action)`: Combines per-`(repositoryId, refName)` `ReentrantLock` with `findByIdForUpdate(repositoryId)` inside a `@Transactional` boundary.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.services.RefConcurrencyLockManagerTest" --rerun-tasks
```
