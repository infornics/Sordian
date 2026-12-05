# Sordian — SaaS & Distribution Implementation Plan

## Objective
Transform Sordian from a self-hosted single-tenant MVP into a multi-tenant, distribution-ready SaaS platform—supporting **Google and GitHub OAuth only** (no email/password auth), a public landing page, isolated authenticated workspaces, per-developer Git push tokens, RBAC, billing, and production hardening.

---

## Phase 1: OAuth-Only Authentication & User Identity
- **No Email/Password Auth**: Disable/omit password-based registration and login entirely.
- **OAuth Providers**:
  - **GitHub OAuth** (primary—also links GitHub username/org memberships).
  - **Google OAuth** (for enterprise/team admins).
- **Strict Single-Provider-Per-Email Policy**:
  - Enforce one OAuth provider per email address (no automatic cross-provider account linking).
  - If a user signed up with Google and later attempts to sign in with GitHub using the same email (or vice versa), reject the login and display a clear error: `"An account with this email already exists using <provider>. Please sign in with <provider>."`
- **Backend (`backend/`)**:
  - Add `users` and `user_oauth_accounts` tables (`V4__users_and_oauth.sql`).
  - Issue short-lived **JWT access tokens** + HTTP-only **refresh cookies** on OAuth callback.
  - Add Spring Security filter validating JWTs on all `/api/v1/**` endpoints (except `/api/v1/webhooks/github` and `/api/v1/auth/**`).
- **Frontend (`web/`)**:
  - `app/(auth)/login/page.tsx`: Clean OAuth-only sign-in page with **"Continue with GitHub"** and **"Continue with Google"** buttons.
  - Route middleware (`middleware.ts`) redirecting unauthenticated users away from authenticated routes.

## Phase 2: Public Landing Page & Separate Authenticated App
- **Public Landing Page (`web/app/page.tsx`)**:
  - Hero section, problem/solution overview, architecture highlights, pricing tiers, and **"Get Started with GitHub / Google"** CTA.
- **Authenticated Workspace (`web/app/(main)/`)**:
  - `/dashboard`: Organization & repository setup wizard.
  - `/policies`: Visual policy editor.
  - `/audit`: Real-time audit log & push inspector.
  - `/team`: Member roles & Git push token management.
  - `/billing`: Plan usage & subscription management.

## Phase 3: Multi-Tenant Isolation & RBAC
- **Tenant Scoping**:
  - Add `organization_members` table (`user_id`, `organization_id`, `role`: `OWNER`, `ADMIN`, `DEVELOPER`, `VIEWER`).
  - Scope all queries in `GovernanceDashboardController` (`GET /api/v1/repositories`, `GET /api/v1/audit-logs`, `PUT /api/v1/repositories/{id}/policy`) to organizations the authenticated user belongs to.
  - Enforce role checks (`OWNER`/`ADMIN` for policy edits and repo enrollment; `DEVELOPER`+ for viewing audit logs).
- **Per-Developer Git Push Tokens**:
  - Add `git_push_tokens` table (hashed PATs with prefix `srd_...`).
  - Enforce HTTP Basic Auth (`Authorization: Basic ...`) on `GitSmartHttpController` (`/{org}/{repo}.git/**`) so every `git push` is attributed to a verified Sordian user (`pusher_id`).

## Phase 4: Billing, Quotas & Rate Limiting
- **Stripe Integration**:
  - Plans: **Free** (1 org, up to 3 repos), **Pro** (unlimited repos, 90-day audit retention), **Enterprise** (custom SLA, drift alerts, SSO).
  - `POST /api/v1/billing/checkout` & `POST /api/v1/webhooks/stripe` to sync subscription status.
- **Quotas & Rate Limiting**:
  - Enforce repo count limits per plan on `POST /api/v1/repositories`.
  - Add per-tenant rate limiting on Git Smart HTTP and REST endpoints.

## Phase 5: Distribution & Production Readiness
- **Primary Hosting (No Docker Required)**:
  - **Backend**: Render (native Java 21 / Gradle build).
  - **Frontend**: Netlify (Next.js App Router).
- **Optional Containerization (EC2 / VPS) & CI/CD**:
  - Multi-stage `Dockerfile` for `backend/` and `web/`, plus `docker-compose.yml` for future EC2/VPS or local full-stack spin-up.
  - GitHub Actions CI running `./gradlew test`, `pnpm build`, and `pnpm lint` on every PR.
- **Observability & Security**:
  - Spring Boot Actuator `/actuator/health` and Prometheus metrics.
  - Strict CORS allowlist (`sordian.cors.allowed-origins` from env, replacing `@CrossOrigin(origins = "*")`).
  - Automated Playwright E2E suite covering OAuth login, repo enrollment, policy update, and audit inspection.
