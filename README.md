# Sordian

**Git Smart HTTP Quarantine & Governance Gateway**

[![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Next.js](https://img.shields.io/badge/Next.js-16.5.0-000000?logo=nextdotjs&logoColor=white)](https://nextjs.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Flyway-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5-3178C6?logo=typescript&logoColor=white)](https://www.typescriptlang.org/)

Sordian is a self-hosted Git Smart HTTP quarantine and governance gateway that sits in front of upstream GitHub repositories. It intercepts `git push` (`git-receive-pack`) traffic, isolates incoming packfiles in a temporary quarantine workspace, evaluates deterministic branch and history policies, and forwards only approved reference updates to GitHub.

---

## Overview

In standard GitHub workflows, developers push directly to remote branches, and branch protection rules are evaluated only after objects reach the upstream repository. Sordian introduces a programmable, auditable write-path gateway between the developer's `git push` and GitHub:

- **Problem Addressed**: Prevents unauthorized direct pushes to protected branches, accidental branch deletions, force-pushes, and unreviewed PR merges before objects are written upstream.
- **Target Audience**: Platform engineering, DevSecOps, and governance teams managing multi-repository GitHub organizations.
- **Core Value Proposition**: Transparent Git Smart HTTP proxying (`git remote set-url --push origin ...`) paired with a durable PostgreSQL state machine, GitHub App authentication, and an admin governance dashboard.

---

## Features

- **Git Smart HTTP Quarantine Gateway**
  - Proxies `GET /{org}/{repo}.git/info/refs?service=git-receive-pack` and `POST /{org}/{repo}.git/git-receive-pack` with `side-band-64k` framing.
  - Isolates incoming packfiles in per-transaction quarantine directories (`/tmp/sordian-quarantine`) before upstream forwarding.
  - Rejects non-push (`git-upload-pack`) requests on the push proxy endpoint.
- **Deterministic Policy Engine**
  - Evaluates protected branch glob patterns (`*`, `**`, `?`), branch deletion bans, and linear history (non-fast-forward) rules via `PolicyEngine`.
  - Enforces atomic multi-ref push evaluation (`evaluatePushBatch`): if any ref in a push fails policy, the entire transaction is aborted.
- **Durable Push State Machine & Recovery**
  - Tracks every push attempt in PostgreSQL (`RECEIVED` -> `VALIDATING` -> `REJECTED` / `FORWARDING` -> `CONFIRMED` / `OUTCOME_UNKNOWN` / `FAILED_RETRYABLE`).
  - Enforces a 30-second timeout bound on upstream forwarding (`UpstreamForwardingWorker`) and reconciles ambiguous outcomes against GitHub's Git Ref API (`PushOutcomeReconciler`).
  - Serializes concurrent pushes to the same branch using in-JVM locks and PostgreSQL `SELECT ... FOR UPDATE` (`RefConcurrencyLockManager`).
- **GitHub App Integration & Webhook Ingestion**
  - Generates short-lived RS256 JWTs from PKCS#8 RSA keys (`GitHubJwtGenerator`) and caches installation access tokens in memory, refreshing 5 minutes before expiration (`InstallationTokenBroker`).
  - Verifies incoming GitHub webhooks at `POST /api/v1/webhooks/github` using constant-time HMAC-SHA256 (`WebhookSignatureVerifier`) and suppresses duplicate deliveries via `webhook_deliveries` (`WebhookDispatcherService`).
- **Pull Request Review Governance & Controlled Merge**
  - Evaluates PR merge eligibility (`PrEligibilityService`): excludes author self-approvals, ignores stale approvals from older commits, and blocks on `CHANGES_REQUESTED`.
  - Performs an anti-TOCTOU pre-merge head SHA check (`PrPreMergeCheckService`) before executing merges via `POST /api/v1/repos/{owner}/{repo}/pulls/{pullNumber}/merge`.
- **Enterprise Audit, Drift Detection & Housekeeping**
  - Append-only `audit_events` log (`AuditEventService`) that scrubs `Bearer` tokens, GitHub tokens, private keys, and sensitive JSON fields before persistence.
  - Scheduled GitHub collaborator permission drift detector (`PermissionDriftDetectorService`) and quarantine disk garbage-collection sweeper (`QuarantineGcSweeperService`).
- **Admin & Governance Dashboard (`web/`)**
  - Next.js App Router dashboard built with `shadcn/ui`, Zustand, and Axios with dedicated pages for **Setup Wizard** (`/`), **Policy Editor** (`/policies`), and **Audit Log** (`/audit`).

---

## Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Lombok, Gradle |
| **Database & Migrations** | PostgreSQL, Flyway (`V1__initial_schema.sql`, `V2__webhook_deliveries.sql`, `V3__audit_events.sql`), H2 (test) |
| **Frontend** | Next.js 16.5.0 (App Router, Turbopack), React 19, TypeScript 5, Tailwind CSS 4, `shadcn/ui`, Zustand, Axios |
| **External Integrations** | GitHub Apps REST API, GitHub Webhooks (HMAC-SHA256), Git CLI (`git-receive-pack`) |

---

## Architecture

```mermaid
flowchart LR
    Dev["Git Client (git push)"] -->|Smart HTTP| Ctrl["GitSmartHttpController"]
    Ctrl --> Quar["Quarantine Workspace"]
    Ctrl --> Policy["PolicyEngine"]
    Ctrl --> SM["PushStateMachineService"]
    SM --> DB[("PostgreSQL (Flyway)")]
    Ctrl --> Worker["UpstreamForwardingWorker"]
    Worker -->|Installation Token| Broker["InstallationTokenBroker"]
    Worker -->|HTTPS Push| GH["GitHub Upstream"]
    Worker -.->|Timeout / Unknown| Rec["PushOutcomeReconciler"]
    Rec -->|GET git/ref| GH

    Admin["Admin Browser"] -->|Next.js App| Web["Sordian Web (/) (/policies) (/audit)"]
    Web -->|Axios| DashAPI["GovernanceDashboardController"]
    DashAPI --> DB
    GH -->|HMAC-SHA256 Webhooks| WH["GitHubWebhookController"]
    WH --> DB
```

### Repository Structure

```text
Sordian/
├── backend/
│   ├── build.gradle
│   └── src/main/
│       ├── java/com/infornics/sordian/
│       │   ├── modules/git/         # Smart HTTP controller, quarantine, pkt-line parser, forwarding, reconciler, GC
│       │   ├── modules/github/      # GitHub App JWT, token broker, webhook receiver & idempotent dispatcher
│       │   ├── modules/governance/  # JPA entities, PolicyEngine, state machine, PR merge, dashboard API
│       │   └── modules/audit/       # Append-only audit bus (secret scrubbing) & permission drift detector
│       └── resources/
│           ├── application.properties
│           └── db/migration/        # Flyway migrations V1..V3
├── web/
│   ├── app/(main)/                  # Dedicated pages: / (Setup Wizard), /policies, /audit
│   ├── components/ui/               # shadcn/ui primitives
│   ├── features/                    # Domain components (repositories, policies, audit)
│   ├── lib/                         # Strict env loader, Axios client, API endpoints
│   ├── store/                       # Zustand global store
│   └── example.env                  # Required frontend environment variables
└── docs/
    ├── Implementation_Plan.md       # Full 8-module engineering blueprint
    ├── Sordian_Postman_Collection.json
    └── modules/                     # Per-module technical documentation & runbooks
```

---

## Prerequisites

- **Java**: JDK 21
- **Node.js & pnpm**: Node.js 20+ and `pnpm`
- **Database**: PostgreSQL (local instance or Supabase)
- **Git CLI**: Installed and available on `PATH`

---

## Installation and Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd Sordian
```

### 2. Backend Setup (`backend/`)

Create `backend/.env` (loaded automatically by Spring Boot via `spring.config.import=optional:file:.env[.properties]`):

```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/sordian
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres

# GitHub App (required for PR merge, drift detection, and webhook verification)
SORDIAN_GITHUB_APP_APP_ID=<your-github-app-id>
SORDIAN_GITHUB_APP_WEBHOOK_SECRET=<your-webhook-secret>
SORDIAN_GITHUB_APP_PRIVATE_KEY_PEM=<single-line-pkcs8-private-key>
```

Start the backend (Flyway applies `V1`–`V3` automatically on startup):

```bash
cd backend
./gradlew bootRun
```

### 3. Frontend Setup (`web/`)

Copy `web/example.env` to `web/.env` and install dependencies:

```bash
cd web
cp example.env .env
pnpm install
pnpm dev
```

Open `http://localhost:3000` in your browser.

---

## Environment Variables

### Backend (`backend/.env`)

| Variable | Required | Description |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | Yes | PostgreSQL JDBC connection URL |
| `SPRING_DATASOURCE_USERNAME` | Yes | PostgreSQL username |
| `SPRING_DATASOURCE_PASSWORD` | Yes | PostgreSQL password |
| `SORDIAN_GITHUB_APP_APP_ID` | For GitHub API | Numeric GitHub App ID |
| `SORDIAN_GITHUB_APP_PRIVATE_KEY_PEM` | For GitHub API | Single-line PKCS#8 RSA private key |
| `SORDIAN_GITHUB_APP_WEBHOOK_SECRET` | For Webhooks | HMAC-SHA256 secret configured on the GitHub App |
| `sordian.drift.check-interval-ms` | No | Drift scan interval in ms (default: `900000`) |
| `sordian.quarantine.gc-interval-ms` | No | Quarantine GC interval in ms (default: `900000`) |

### Frontend (`web/.env`)

Both variables are required; `web/lib/env.ts` throws an error if either is missing.

| Variable | Required | Example |
| :--- | :--- | :--- |
| `NEXT_PUBLIC_API_BASE_URL` | Yes | `http://localhost:8080` |
| `NEXT_PUBLIC_SORDIAN_GIT_HOST` | Yes | `http://localhost:8080` |

---

## API Documentation

A Postman collection is available at [`docs/Sordian_Postman_Collection.json`](./docs/Sordian_Postman_Collection.json).

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/{org}/{repo}.git/info/refs?service=git-receive-pack` | Git Smart HTTP ref advertisement |
| `POST` | `/{org}/{repo}.git/git-receive-pack` | Receives packfile into quarantine, evaluates policy, forwards upstream |
| `POST` | `/api/v1/webhooks/github` | Verifies `X-Hub-Signature-256` and dispatches GitHub events idempotently |
| `POST` | `/api/v1/repos/{owner}/{repo}/pulls/{pullNumber}/merge` | Evaluates PR approvals + anti-TOCTOU SHA check and merges via GitHub |
| `GET` | `/api/v1/repositories` | Lists enrolled repositories |
| `POST` | `/api/v1/repositories` | Enrolls an organization and repository |
| `GET` | `/api/v1/repositories/{repoId}/policy` | Fetches latest policy version for a repository |
| `PUT` | `/api/v1/repositories/{repoId}/policy` | Creates a new policy version for a repository |
| `GET` | `/api/v1/audit-logs` | Lists push attempt audit records |

---

## Available Scripts & Testing

### Backend (`backend/`)

```bash
./gradlew test          # Run all unit and integration tests
./gradlew compileJava   # Compile Java sources
./gradlew bootRun       # Start Spring Boot server on port 8080
```

### Frontend (`web/`)

```bash
pnpm dev                # Start Next.js development server on port 3000
pnpm build              # Run TypeScript check and production build
pnpm lint               # Run ESLint
```

---

## Documentation

- [Implementation Plan](./docs/Implementation_Plan.md)
- [Module 1: Git Smart HTTP Transport & Quarantine Gateway](./docs/modules/Module%201:%20Git%20Smart%20HTTP%20Transport%20%26%20Quarantine%20Gateway%20Prototype/README.md)
- [Module 2: Core Domain Model, Persistence & Policy Engine](./docs/modules/Module%202:%20Core%20Domain%20Model,%20Persistence%20%26%20Policy%20Engine/README.md)
- [Module 3: GitHub App Integration & Webhook Ingestion Engine](./docs/modules/Module%203:%20GitHub%20App%20Integration%20%26%20Webhook%20Ingestion%20Engine/README.md)
- [Module 4: End-to-End Push Orchestrator & Durable Recovery State Machine](./docs/modules/Module%204:%20End-to-End%20Push%20Orchestrator%20%26%20Durable%20Recovery%20State%20Machine/README.md)
- [Module 5: Pull Request Review Governance & Controlled Merge Service](./docs/modules/Module%205:%20Pull%20Request%20Review%20Governance%20%26%20Controlled%20Merge%20Service/README.md)
- [Module 6: Enterprise Audit, Security Drift & Health Monitor](./docs/modules/Module%206:%20Enterprise%20Audit,%20Security%20Drift%20%26%20Health%20Monitor/README.md)
- [Module 8: Operational Runbook & Disaster Recovery](./docs/modules/Module%208:%20System%20Hardening,%20E2E%20Verification%20%26%20Rollout/01_Operational_Runbook_and_DR.md)
