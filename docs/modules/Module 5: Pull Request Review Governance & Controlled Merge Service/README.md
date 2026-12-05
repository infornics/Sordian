# Module 5: Pull Request Review Governance & Controlled Merge Service

This module enforces Pull Request approval rules (author exclusion, freshness, and `min_approvals`), prevents TOCTOU race conditions before merging, and executes controlled merges via the GitHub REST API.

## Documentation Index

1. [01_PR_Eligibility_Evaluation.md](./01_PR_Eligibility_Evaluation.md) — `PrEligibilityService` review filtering and approval counting.
2. [02_Pre_Merge_Anti_TOCTOU.md](./02_Pre_Merge_Anti_TOCTOU.md) — `PrPreMergeCheckService` anti-TOCTOU head SHA verification.
3. [03_Authorized_Merge_Executor.md](./03_Authorized_Merge_Executor.md) — `PrMergeExecutorService` and `POST /api/v1/repos/{owner}/{repo}/pulls/{pullNumber}/merge`.
