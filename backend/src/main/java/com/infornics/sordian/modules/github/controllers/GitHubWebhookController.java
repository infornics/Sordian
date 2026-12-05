package com.infornics.sordian.modules.github.controllers;

import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.WebhookDispatcherService;
import com.infornics.sordian.modules.github.services.WebhookDispatcherService.DispatchResult;
import com.infornics.sordian.modules.github.services.WebhookSignatureVerifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Receives GitHub App webhooks at {@code /api/v1/webhooks/github} and enforces
 * HMAC-SHA256 signature verification before any payload processing.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks/github")
@RequiredArgsConstructor
public class GitHubWebhookController {

    private final GitHubAppProperties properties;
    private final WebhookSignatureVerifier signatureVerifier;
    private final WebhookDispatcherService dispatcherService;

    @PostMapping
    public ResponseEntity<String> handleWebhook(
            @RequestBody(required = false) byte[] rawPayload,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestHeader(value = "X-GitHub-Event", required = false) String eventType,
            @RequestHeader(value = "X-GitHub-Delivery", required = false) String deliveryId) {

        byte[] payload = rawPayload != null ? rawPayload : new byte[0];

        if (!signatureVerifier.isValid(payload, signature, properties.getWebhookSecret())) {
            log.warn("Rejected GitHub webhook with invalid or missing signature (event={}, delivery={})",
                    eventType, deliveryId);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid webhook signature");
        }

        DispatchResult result = dispatcherService.dispatch(deliveryId, eventType, payload);
        if (result == DispatchResult.DUPLICATE) {
            return ResponseEntity.ok("Duplicate delivery ignored");
        }
        return ResponseEntity.accepted().body("Webhook accepted");
    }
}
