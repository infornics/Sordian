package com.infornics.sordian.modules.github.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.WebhookDispatcherService;
import com.infornics.sordian.modules.github.services.WebhookDispatcherService.DispatchResult;
import com.infornics.sordian.modules.github.services.WebhookSignatureVerifier;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(GitHubWebhookController.class)
@Import({GitHubAppProperties.class, WebhookSignatureVerifier.class})
@TestPropertySource(properties = "sordian.github.app.webhook-secret=test-webhook-secret")
class GitHubWebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WebhookSignatureVerifier verifier;

    @MockBean
    private WebhookDispatcherService dispatcherService;

    @Test
    void handleWebhook_validSignature_returnsAccepted() throws Exception {
        when(dispatcherService.dispatch(eq("delivery-123"), eq("ping"), any()))
                .thenReturn(DispatchResult.PROCESSED);
        String payload = "{\"zen\":\"Keep it logically awesome.\"}";
        String sig = "sha256=" + verifier.computeHmacSha256Hex(
                payload.getBytes(StandardCharsets.UTF_8), "test-webhook-secret");

        mockMvc.perform(post("/api/v1/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", sig)
                        .header("X-GitHub-Event", "ping")
                        .header("X-GitHub-Delivery", "delivery-123")
                        .content(payload))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Webhook accepted"));
    }

    @Test
    void handleWebhook_invalidSignature_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", "sha256=deadbeef")
                        .header("X-GitHub-Event", "push")
                        .header("X-GitHub-Delivery", "delivery-456")
                        .content("{\"ref\":\"refs/heads/main\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid webhook signature"));
    }

    @Test
    void handleWebhook_duplicateDelivery_returnsOk() throws Exception {
        when(dispatcherService.dispatch(eq("delivery-dup"), eq("push"), any()))
                .thenReturn(DispatchResult.DUPLICATE);
        String payload = "{\"ref\":\"refs/heads/main\"}";
        String sig = "sha256=" + verifier.computeHmacSha256Hex(
                payload.getBytes(StandardCharsets.UTF_8), "test-webhook-secret");

        mockMvc.perform(post("/api/v1/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Hub-Signature-256", sig)
                        .header("X-GitHub-Event", "push")
                        .header("X-GitHub-Delivery", "delivery-dup")
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().string("Duplicate delivery ignored"));
    }

    @Test
    void handleWebhook_missingSignature_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/webhooks/github")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
