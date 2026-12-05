# Step 3.2: Secure Webhook Receiver

## Overview
Exposes `POST /api/v1/webhooks/github` to receive GitHub App webhook events and immediately verify the `X-Hub-Signature-256` HMAC-SHA256 signature against `sordian.github.app.webhook-secret`.

## Components
- **`WebhookSignatureVerifier`** (`com.infornics.sordian.modules.github.services.WebhookSignatureVerifier`):
  - Computes `HmacSHA256` over the raw request body bytes and compares against `sha256=<hex>` using constant-time `MessageDigest.isEqual(...)`.
- **`GitHubWebhookController`** (`com.infornics.sordian.modules.github.controllers.GitHubWebhookController`):
  - Maps `POST /api/v1/webhooks/github`.
  - Reads `X-Hub-Signature-256`, `X-GitHub-Event`, and `X-GitHub-Delivery` headers.
  - Returns `401 Unauthorized` and logs a warning if the signature is missing or invalid; otherwise returns `202 Accepted`.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.github.*" --rerun-tasks
```
