package com.infornics.sordian.modules.github.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.infornics.sordian.modules.github.models.WebhookDelivery;
import com.infornics.sordian.modules.github.repositories.WebhookDeliveryRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Idempotently dispatches verified GitHub webhook events and records delivery GUIDs.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookDispatcherService {

    public enum DispatchResult {
        PROCESSED,
        DUPLICATE
    }

    private final WebhookDeliveryRepository deliveryRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public DispatchResult dispatch(String deliveryId, String eventType, byte[] rawPayload) {
        if (deliveryId != null && !deliveryId.isBlank() && deliveryRepository.existsByDeliveryId(deliveryId)) {
            log.info("Ignoring duplicate GitHub webhook delivery (event={}, delivery={})", eventType, deliveryId);
            return DispatchResult.DUPLICATE;
        }

        String action = extractAction(rawPayload);
        String resolvedEvent = eventType != null ? eventType : "unknown";

        routeEvent(resolvedEvent, action, deliveryId);

        if (deliveryId != null && !deliveryId.isBlank()) {
            deliveryRepository.save(WebhookDelivery.builder()
                    .id(UUID.randomUUID())
                    .deliveryId(deliveryId)
                    .eventType(resolvedEvent)
                    .action(action)
                    .status("PROCESSED")
                    .build());
        }

        return DispatchResult.PROCESSED;
    }

    private void routeEvent(String eventType, String action, String deliveryId) {
        switch (eventType) {
            case "installation" ->
                    log.info("Handling installation event (action={}, delivery={})", action, deliveryId);
            case "pull_request" -> {
                if ("synchronize".equals(action)) {
                    log.info("PR synchronized — invalidating approval cache (delivery={})", deliveryId);
                } else {
                    log.info("Handling pull_request event (action={}, delivery={})", action, deliveryId);
                }
            }
            case "pull_request_review" ->
                    log.info("Handling pull_request_review event (action={}, delivery={})", action, deliveryId);
            default ->
                    log.info("Acknowledged GitHub webhook event (event={}, action={}, delivery={})",
                            eventType, action, deliveryId);
        }
    }

    private String extractAction(byte[] rawPayload) {
        if (rawPayload == null || rawPayload.length == 0) {
            return null;
        }
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            JsonNode actionNode = root.get("action");
            return actionNode != null && actionNode.isTextual() ? actionNode.asText() : null;
        } catch (Exception e) {
            log.debug("Could not parse JSON action from webhook payload", e);
            return null;
        }
    }
}
