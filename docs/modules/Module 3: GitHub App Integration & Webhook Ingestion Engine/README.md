# Module 3: GitHub App Integration & Webhook Ingestion Engine

This module handles GitHub App authentication (RS256 JWTs + cached installation access tokens), secure webhook ingestion, and idempotent webhook dispatching.

## Documentation Index

1. [01_GitHub_App_Auth_and_Token_Broker.md](./01_GitHub_App_Auth_and_Token_Broker.md) — RS256 JWT generation (`GitHubJwtGenerator`) and installation token caching (`InstallationTokenBroker`).
2. [02_Secure_Webhook_Receiver.md](./02_Secure_Webhook_Receiver.md) — `POST /api/v1/webhooks/github` endpoint and HMAC-SHA256 signature verification.
3. [03_Idempotent_Webhook_Dispatcher.md](./03_Idempotent_Webhook_Dispatcher.md) — `webhook_deliveries` persistence, duplicate suppression (`200 OK`), and event routing.
