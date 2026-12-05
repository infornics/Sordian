# Step 5.1: PR Eligibility Evaluation Engine

## Overview
Evaluates whether a Pull Request is eligible to merge by fetching its reviews from GitHub (`GET /repos/{owner}/{repo}/pulls/{pull_number}/reviews`) and applying `RepositoryPolicy` rules.

## Rules Enforced
1. **Author exclusion (FR-08)**: Excludes the PR author's own approval unless `allowAuthorApproval` is `true`.
2. **Latest review per reviewer**: Only the latest decision (`APPROVED`, `CHANGES_REQUESTED`, `DISMISSED`) per reviewer is considered.
3. **Freshness check**: Excludes `APPROVED` reviews whose `commit_id` does not match the current PR head SHA.
4. **Blocking changes**: Any latest `CHANGES_REQUESTED` review blocks merge eligibility.
5. **Threshold**: Requires `validApprovals >= minApprovals`.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.governance.services.PrEligibilityServiceTest" --rerun-tasks
```
