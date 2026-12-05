# Step 2.1: PostgreSQL Schema & Flyway Migrations

## Overview
Establishes the core governance persistence layer using Flyway SQL migrations and Spring Data JPA entities/repositories in `com.infornics.sordian.modules.governance`.

## Schema (`V1__initial_schema.sql`)
1. **`organizations`**: `id` (UUID PK), `slug` (unique), `name`, `github_installation_id`, `created_at`, `updated_at`.
   - Indexes: `idx_organizations_slug`, `idx_organizations_github_installation_id`.
2. **`repositories`**: `id` (UUID PK), `organization_id` (FK -> `organizations.id` ON DELETE CASCADE), `github_repo_id` (unique), `name`, `default_branch` (`'main'`), `is_active` (`TRUE`), `created_at`, `updated_at`, unique constraint `uq_repo_org_name (organization_id, name)`.
   - Indexes: `idx_repositories_org_id`, `idx_repositories_name`.
3. **`repository_policies`**: `id` (UUID PK), `repository_id` (FK -> `repositories.id` ON DELETE CASCADE), `version` (`1`), `protected_branch_patterns` (`'main,master,release/*'`), `min_approvals` (`1`), `allow_author_approval` (`FALSE`), `enforce_linear_history` (`TRUE`), `allow_branch_deletion` (`FALSE`), `created_at`, `created_by` (`'system'`), unique constraint `uq_policy_repo_version (repository_id, version)`.
   - Index: `idx_repository_policies_repo_id`.
4. **`push_attempts`**: `id` (UUID PK), `repository_id` (FK -> `repositories.id` ON DELETE CASCADE), `pusher_id`, `ref_name`, `old_oid`, `new_oid`, `status`, `rejection_reason`, `duration_ms`, `created_at`.
   - Indexes: `idx_push_attempts_repo_id`, `idx_push_attempts_created_at`, `idx_push_attempts_status`.

## JPA Entities & Repositories
- **Models** (`com.infornics.sordian.modules.governance.models`): `Organization`, `Repository`, `RepositoryPolicy`, `PushAttempt`.
- **Repositories** (`com.infornics.sordian.modules.governance.repositories`): `OrganizationRepository`, `GitRepositoryRepository`, `RepositoryPolicyRepository`, `PushAttemptRepository`.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.repositories.GovernancePersistenceIntegrationTest" --rerun-tasks
```
