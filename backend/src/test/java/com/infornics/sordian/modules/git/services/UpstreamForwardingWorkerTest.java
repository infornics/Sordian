package com.infornics.sordian.modules.git.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.infornics.sordian.modules.git.models.RefCommand;
import com.infornics.sordian.modules.git.models.UpstreamForwardResult;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PushAttemptStatus;
import com.infornics.sordian.modules.governance.services.PushStateMachineService;
import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpstreamForwardingWorkerTest {

    @Mock
    private InstallationTokenBroker tokenBroker;

    @Mock
    private GitUpstreamForwarderService forwarderService;

    @Mock
    private PushStateMachineService stateMachineService;

    @InjectMocks
    private UpstreamForwardingWorker worker;

    @Test
    void forwardWithTimeout_success_transitionsToConfirmed() throws Exception {
        UUID attemptId = UUID.randomUUID();
        File qDir = new File("/tmp/q");
        List<RefCommand> cmds = List.of(RefCommand.builder()
                .oldOid("1111").newOid("2222").refName("refs/heads/feature").build());

        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_token");
        when(forwarderService.forwardRefs(qDir, "org", "repo", cmds))
                .thenReturn(UpstreamForwardResult.builder().success(true).exitCode(0).build());

        UpstreamForwardResult result = worker.forwardWithTimeout(
                attemptId, 42L, qDir, "org", "repo", cmds, Duration.ofSeconds(5));

        assertThat(result.isSuccess()).isTrue();
        verify(stateMachineService).transition(eq(attemptId), eq(PushAttemptStatus.FORWARDING), eq(null), anyLong());
        verify(stateMachineService).transition(eq(attemptId), eq(PushAttemptStatus.CONFIRMED), eq(null), anyLong());
    }

    @Test
    void forwardWithTimeout_timeout_transitionsToOutcomeUnknown() throws Exception {
        UUID attemptId = UUID.randomUUID();
        File qDir = new File("/tmp/q");
        List<RefCommand> cmds = List.of(RefCommand.builder()
                .oldOid("1111").newOid("2222").refName("refs/heads/feature").build());

        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_token");
        when(forwarderService.forwardRefs(any(), any(), any(), any())).thenAnswer(inv -> {
            Thread.sleep(300);
            return UpstreamForwardResult.builder().success(true).build();
        });

        UpstreamForwardResult result = worker.forwardWithTimeout(
                attemptId, 42L, qDir, "org", "repo", cmds, Duration.ofMillis(50));

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getStandardError()).contains("timed out");
        verify(stateMachineService).transition(
                eq(attemptId), eq(PushAttemptStatus.OUTCOME_UNKNOWN), eq("Upstream push timed out"), anyLong());
    }
}
