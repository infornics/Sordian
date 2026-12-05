# Module 8: Operational Runbook, Benchmarking & Disaster Recovery

## 1. Staging End-to-End Rehearsal Checklist
Verified against `infornics/test-repo` + Supabase PostgreSQL + Cloudflare Tunnel:
- Clone/fetch directly from GitHub; push through Sordian (`git remote set-url --push origin <sordian-url>`).
- Feature branch push passes policy & forwards upstream.
- Branch deletion / protected branch push is rejected with `[SORDIAN REJECTED]`.
- PR merge endpoint enforces `min_approvals` and anti-TOCTOU head SHA check.
- Webhooks verified via `X-Hub-Signature-256` and deduplicated via `webhook_deliveries`.

## 2. Load & Latency Benchmarking
- **Target**: `< 350ms` added gateway overhead for typical push payloads (`< 5MB`).
- **Quick check**:
  ```bash
  time git push http://localhost:8080/infornics/test-repo.git <branch>
  ```
  Compare against direct `git push` to GitHub.

## 3. Database Backup & Restore (Supabase / PostgreSQL)
- **Backup**:
  ```bash
  pg_dump "$SPRING_DATASOURCE_URL" --format=custom --file="sordian_backup_$(date +%F).dump"
  ```
- **Restore**:
  ```bash
  pg_restore --clean --if-exists --dbname="$SPRING_DATASOURCE_URL" sordian_backup_YYYY-MM-DD.dump
  ```

## 4. Emergency Bypass Protocol (Gateway Outage)
If Sordian is unavailable for an extended period and urgent hotfixes must land:
1. Temporarily restore direct GitHub push URL for the affected developer:
   ```bash
   git remote set-url --push origin https://github.com/<org>/<repo>.git
   ```
2. Record the bypass in `audit_events` once Sordian is restored and run `PermissionDriftDetectorService` to reconcile.
