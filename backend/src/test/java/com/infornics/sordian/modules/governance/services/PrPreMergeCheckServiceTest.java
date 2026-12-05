package com.infornics.sordian.modules.governance.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.services.PrPreMergeCheckService.PreMergeCheckResult;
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
class PrPreMergeCheckServiceTest {

    @Mock
    private InstallationTokenBroker tokenBroker;

    private MockRestServiceServer mockServer;
    private PrPreMergeCheckService service;

    @BeforeEach
    void setUp() {
        GitHubAppProperties props = new GitHubAppProperties();
        props.setApiBaseUrl("https://api.github.com");
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        service = new PrPreMergeCheckService(props, tokenBroker, builder.build());
    }

    @Test
    void verifyHeadShaUnchanged_matchingSha_returnsSafeToMerge() {
        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_tok");
        mockServer.expect(requestTo("https://api.github.com/repos/infornics/sordian/pulls/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"head\":{\"sha\":\"abc123\"}}", MediaType.APPLICATION_JSON));

        PreMergeCheckResult result = service.verifyHeadShaUnchanged(42L, "infornics", "sordian", 7, "abc123");

        assertThat(result.isSafeToMerge()).isTrue();
        assertThat(result.getActualHeadSha()).isEqualTo("abc123");
        mockServer.verify();
    }

    @Test
    void verifyHeadShaUnchanged_changedSha_abortsMerge() {
        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_tok");
        mockServer.expect(requestTo("https://api.github.com/repos/infornics/sordian/pulls/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"head\":{\"sha\":\"def456\"}}", MediaType.APPLICATION_JSON));

        PreMergeCheckResult result = service.verifyHeadShaUnchanged(42L, "infornics", "sordian", 7, "abc123");

        assertThat(result.isSafeToMerge()).isFalse();
        assertThat(result.getActualHeadSha()).isEqualTo("def456");
        assertThat(result.getReason()).contains("Merge aborted; re-evaluation required");
        mockServer.verify();
    }
}
