# Step 3.1: GitHub App Authentication & Installation Token Broker

## Overview
Authenticates Sordian as a GitHub App by signing short-lived RS256 JWTs with a PKCS#8 RSA private key and exchanging them for installation access tokens cached in memory.

## Components
- **`GitHubAppProperties`** (`com.infornics.sordian.modules.github.config.GitHubAppProperties`):
  - Bound to `sordian.github.app.*` (`appId`, `privateKeyPem`, `apiBaseUrl`, `tokenRefreshBufferSeconds` defaulting to `300`).
- **`GitHubJwtGenerator`** (`com.infornics.sordian.modules.github.services.GitHubJwtGenerator`):
  - Parses PKCS#8 PEM private keys (`-----BEGIN PRIVATE KEY-----`) and signs `{"alg":"RS256","typ":"JWT"}` tokens with `iat` (`now - 60s`), `exp` (`now + 540s`), and `iss` (`appId`).
- **`InstallationTokenBroker`** (`com.infornics.sordian.modules.github.services.InstallationTokenBroker`):
  - Maintains a thread-safe `ConcurrentHashMap<Long, CachedToken>` keyed by `installationId`.
  - Calls `POST {apiBaseUrl}/app/installations/{installationId}/access_tokens` with `Bearer <jwt>` and refreshes cached tokens 5 minutes (`tokenRefreshBufferSeconds`) before `expires_at`.

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.github.*" --rerun-tasks
```
