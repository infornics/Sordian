# Sordian — Git Smart HTTP Quarantine & Governance Gateway

Sordian is a **Git Smart HTTP quarantine and governance gateway** that sits in front of upstream GitHub repositories. It intercepts `git push` (`git-receive-pack`) traffic, isolates incoming packfiles in a temporary quarantine workspace, enforces deterministic branch/history/PR policies, and only forwards approved updates to GitHub.

## Architecture Overview

- **Backend (`backend/`)**: Spring Boot 3.3.5 (Java 21), Spring Data JPA, Flyway PostgreSQL migrations, Git Smart HTTP controller, GitHub App RS256 JWT + installation token broker, HMAC-SHA256 webhook receiver, durable push state machine, and scheduled drift/GC sweepers.
- **Frontend (`web/`)**: Next.js 16 (App Router, TypeScript), `shadcn/ui`, Zustand, and Axios — providing dedicated pages for:
  - `/` — Repository & Write-Path Setup Wizard
  - `/policies` — Visual Policy Editor
  - `/audit` — Real-Time Audit Log & Push Inspector
- **Documentation (`docs/`)**: Detailed module docs in `docs/modules/` and the full blueprint in [Implementation_Plan.md](./docs/Implementation_Plan.md).

## Quick Start (Local Development)

### 1. Backend
Create `backend/.env`:
```properties
SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:5432/postgres?sslmode=require
SPRING_DATASOURCE_USERNAME=<user>
SPRING_DATASOURCE_PASSWORD=<password>
SORDIAN_GITHUB_APP_APP_ID=<github-app-id>
SORDIAN_GITHUB_APP_WEBHOOK_SECRET=<webhook-secret>
SORDIAN_GITHUB_APP_PRIVATE_KEY_PEM=<single-line-pkcs8-pem>
```

Run tests and start the server:
```bash
cd backend
./gradlew test
./gradlew bootRun
```

### 2. Frontend
Copy `web/example.env` to `web/.env` and start the dev server:
```bash
cd web
cp example.env .env
pnpm install
pnpm dev
```

Open `http://localhost:3000` to access the Sordian Governance Gateway dashboard.
