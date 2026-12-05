package com.infornics.sordian.modules.governance.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PrEligibilityResult;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import com.infornics.sordian.modules.governance.services.PrMergeExecutorService.PrMergeResult;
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
class PrMergeExecutorServiceTest {

    @Mock
    private InstallationTokenBroker tokenBroker;

    @Mock
    private PrEligibilityService eligibilityService;

    @Mock
    private PrPreMergeCheckService preMergeCheckService;

    private MockRestServiceServer mockServer;
    private PrMergeExecutorService executorService;

    @BeforeEach
    void setUp() {
        GitHubAppProperties props = new GitHubAppProperties();
        props.setApiBaseUrl("https://api.github.com");
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        executorService = new PrMergeExecutorService(
                props, tokenBroker, eligibilityService, preMergeCheckService, builder.build());
    }

    @Test
    void executeMerge_eligibleAndUnchangedSha_mergesSuccessfully() {
        RepositoryPolicy policy = RepositoryPolicy.builder().minApprovals(1).build();
        when(eligibilityService.fetchAndEvaluate(42L, "infornics", "sordian", 7, "author", "abc123", policy))
                .thenReturn(PrEligibilityResult.builder().eligible(true).validApprovals(1).requiredApprovals(1).build());
        when(preMergeCheckService.verifyHeadShaUnchanged(42L, "infornics", "sordian", 7, "abc123"))
                .thenReturn(PreMergeCheckResult.builder().safeToMerge(true).actualHeadSha("abc123").build());
        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_tok");

        mockServer.expect(requestTo("https://api.github.com/repos/infornics/sordian/pulls/7/merge"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess(
                        "{\"sha\":\"merge999\",\"merged\":true,\"message\":\"Pull Request successfully merged\"}",
                        MediaType.APPLICATION_JSON));

        PrMergeResult result = executorService.executeMerge(
                42L, "infornics", "sordian", 7, "abc123", "author", policy, "squash");

        assertThat(result.isMerged()).isTrue();
        assertThat(result.getMergeCommitSha()).isEqualTo("merge999");
        mockServer.verify();
    }

    @Test
    void executeMerge_notEligible_abortsWithoutCallingGitHubMerge() {
        RepositoryPolicy policy = RepositoryPolicy.builder().minApprovals(1).build();
        when(eligibilityService.fetchAndEvaluate(42L, "infornics", "sordian", 7, "author", "abc123", policy))
                .thenReturn(PrEligibilityResult.builder()
                        .eligible(false).reason("Insufficient valid approvals: 0 of 1 required.").build());

        PrMergeResult result = executorService.executeMerge(
                42L, "infornics", "sordian", 7, "abc123", "author", policy, "squash");

        assertThat(result.isMerged()).isFalse();
        assertThat(result.getMessage()).contains("Insufficient valid approvals");
    }

    @Test
    void executeMerge_shaChanged_abortsWithoutCallingGitHubMerge() {
        RepositoryPolicy policy = RepositoryPolicy.builder().minApprovals(1).build();
        when(eligibilityService.fetchAndEvaluate(42L, "infornics", "sordian", 7, "author", "abc123", policy))
                .thenReturn(PrEligibilityResult.builder().eligible(true).validApprovals(1).requiredApprovals(1).build());
        when(preMergeCheckService.verifyHeadShaUnchanged(42L, "infornics", "sordian", 7, "abc123"))
                .thenReturn(PreMergeCheckResult.builder()
                        .safeToMerge(false).reason("PR head SHA changed. Merge aborted; re-evaluation required.").build());

        PrMergeResult result = executorService.executeMerge(
                42L, "infornics", "sordian", 7, "abc123", "author", policy, "squash");

        assertThat(result.isMerged()).isFalse();
        assertThat(result.getMessage()).contains("Merge aborted");
    }
}
