package com.infornics.sordian.modules.audit.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.infornics.sordian.modules.audit.services.PermissionDriftDetectorService.DriftCheckResult;
import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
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
class PermissionDriftDetectorServiceTest {

    @Mock
    private InstallationTokenBroker tokenBroker;

    @Mock
    private GitRepositoryRepository gitRepositoryRepository;

    @Mock
    private AuditEventService auditEventService;

    private MockRestServiceServer mockServer;
    private PermissionDriftDetectorService service;

    @BeforeEach
    void setUp() {
        GitHubAppProperties props = new GitHubAppProperties();
        props.setApiBaseUrl("https://api.github.com");
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        service = new PermissionDriftDetectorService(
                props, tokenBroker, gitRepositoryRepository, auditEventService, builder.build());
    }

    @Test
    void checkRepositoryDrift_adminCollaborator_flagsDriftAndAudits() {
        UUID repoId = UUID.randomUUID();
        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_tok");
        mockServer.expect(requestTo("https://api.github.com/repos/infornics/test-repo/collaborators"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[{\"login\":\"rogue-dev\",\"permissions\":{\"admin\":true,\"maintain\":false,\"push\":true}},"
                                + "{\"login\":\"readonly-bot\",\"permissions\":{\"admin\":false,\"maintain\":false,\"push\":false}}]",
                        MediaType.APPLICATION_JSON));

        DriftCheckResult result = service.checkRepositoryDrift(42L, "infornics", "test-repo", repoId);

        assertThat(result.isDriftDetected()).isTrue();
        assertThat(result.getDriftedUsers()).containsExactly("rogue-dev");
        verify(auditEventService).record(
                any(), eq("drift-detector"), eq("PERMISSION_DRIFT_DETECTED"), eq(repoId), any(), eq(null));
        mockServer.verify();
    }
}
