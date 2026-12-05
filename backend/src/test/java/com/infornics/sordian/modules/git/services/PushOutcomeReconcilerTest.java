package com.infornics.sordian.modules.git.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PushAttemptStatus;
import com.infornics.sordian.modules.governance.services.PushStateMachineService;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class PushOutcomeReconcilerTest {

    @Mock
    private InstallationTokenBroker tokenBroker;

    @Mock
    private PushStateMachineService stateMachineService;

    private MockRestServiceServer mockServer;
    private PushOutcomeReconciler reconciler;

    @BeforeEach
    void setUp() {
        GitHubAppProperties props = new GitHubAppProperties();
        props.setApiBaseUrl("https://api.github.com");

        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        reconciler = new PushOutcomeReconciler(props, tokenBroker, stateMachineService, builder.build());
    }

    @Test
    void reconcile_matchingSha_transitionsToConfirmed() {
        UUID attemptId = UUID.randomUUID();
        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_tok");

        mockServer.expect(requestTo("https://api.github.com/repos/infornics/sordian/git/ref/heads/feature/x"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"object\":{\"sha\":\"2222\"}}", MediaType.APPLICATION_JSON));

        PushAttemptStatus status = reconciler.reconcile(
                attemptId, 42L, "infornics", "sordian", "refs/heads/feature/x", "2222");

        assertThat(status).isEqualTo(PushAttemptStatus.CONFIRMED);
        verify(stateMachineService).transition(attemptId, PushAttemptStatus.CONFIRMED, null, -1L);
        mockServer.verify();
    }

    @Test
    void reconcile_mismatchedOrMissingSha_transitionsToFailedRetryable() {
        UUID attemptId = UUID.randomUUID();
        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_tok");

        mockServer.expect(requestTo("https://api.github.com/repos/infornics/sordian/git/ref/heads/feature/x"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withResourceNotFound());

        PushAttemptStatus status = reconciler.reconcile(
                attemptId, 42L, "infornics", "sordian", "refs/heads/feature/x", "2222");

        assertThat(status).isEqualTo(PushAttemptStatus.FAILED_RETRYABLE);
        verify(stateMachineService).transition(
                eq(attemptId), eq(PushAttemptStatus.FAILED_RETRYABLE), eq(PushOutcomeReconciler.RETRY_MESSAGE), eq(-1L));
        mockServer.verify();
    }
}
