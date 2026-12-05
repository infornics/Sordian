# Step 3.3: Idempotent Webhook Dispatcher

## Overview
Prevents duplicate webhook processing by recording every `X-GitHub-Delivery` GUID in PostgreSQL (`webhook_deliveries`) and routing core GitHub App events (`installation`, `pull_request`, `pull_request_review`).

## Components
- **Flyway Migration** (`V2__webhook_deliveries.sql`): Creates `webhook_deliveries` (`id`, `delivery_id` unique, `event_type`, `action`, `status`, `received_at`) and `idx_webhook_deliveries_delivery_id`.
- **`WebhookDelivery` & `WebhookDeliveryRepository`** (`com.infornics.sordian.modules.github.{models,repositories}`): JPA entity and `existsByDeliveryId(String)` lookup.
- **`WebhookDispatcherService`** (`com.infornics.sordian.modules.github.services.WebhookDispatcherService`):
  - Returns `DUPLICATE` if `deliveryId` was already recorded (controller responds `200 OK`).
  - Routes `installation`, `pull_request` (`synchronize` -> invalidates approval cache), and `pull_request_review`, persists the delivery GUID, and returns `PROCESSED` (controller responds `202 Accepted`).

## Verification
```bash
cd backend && ./gradlew test --tests "com.infornics.sordian.modules.github.*" --rerun-tasks
```
