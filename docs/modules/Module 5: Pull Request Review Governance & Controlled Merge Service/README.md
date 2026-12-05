# Module 5: Pull Request Review Governance & Controlled Merge Service

This module enforces Pull Request approval rules (author exclusion, freshness, and `min_approvals`), prevents TOCTOU race conditions before merging, and executes controlled merges via the GitHub REST API.

## Documentation Index

1. [01_PR_Eligibility_Evaluation.md](./01_PR_Eligibility_Evaluation.md) — `PrEligibilityService` review filtering and approval counting.
2. **Step 5.2 — Pre-Merge Double Check (Anti-TOCTOU)**: *Pending*.
3. **Step 5.3 — Authorized Merge Executor**: *Pending*.
