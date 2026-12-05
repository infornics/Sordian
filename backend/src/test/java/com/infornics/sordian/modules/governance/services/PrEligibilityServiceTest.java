package com.infornics.sordian.modules.governance.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import com.infornics.sordian.modules.github.services.InstallationTokenBroker;
import com.infornics.sordian.modules.governance.models.PrEligibilityResult;
import com.infornics.sordian.modules.governance.models.PrReviewDto;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import java.util.List;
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
class PrEligibilityServiceTest {

    private static final String HEAD_SHA = "abc123";

    @Mock
    private InstallationTokenBroker tokenBroker;

    private MockRestServiceServer mockServer;
    private PrEligibilityService service;

    @BeforeEach
    void setUp() {
        GitHubAppProperties props = new GitHubAppProperties();
        props.setApiBaseUrl("https://api.github.com");
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        service = new PrEligibilityService(props, tokenBroker, builder.build());
    }

    @Test
    void evaluateReviews_excludesAuthorAndStaleApprovals() {
        RepositoryPolicy policy = RepositoryPolicy.builder()
                .minApprovals(1)
                .allowAuthorApproval(false)
                .build();

        List<PrReviewDto> reviews = List.of(
                PrReviewDto.builder().reviewerLogin("author").state("APPROVED").commitId(HEAD_SHA).build(),
                PrReviewDto.builder().reviewerLogin("alice").state("APPROVED").commitId("old-sha").build()
        );

        PrEligibilityResult result = service.evaluateReviews(reviews, "author", HEAD_SHA, policy);

        assertThat(result.isEligible()).isFalse();
        assertThat(result.getValidApprovals()).isZero();
    }

    @Test
    void evaluateReviews_latestReviewPerUserWins() {
        RepositoryPolicy policy = RepositoryPolicy.builder().minApprovals(1).build();

        List<PrReviewDto> reviews = List.of(
                PrReviewDto.builder().reviewerLogin("alice").state("CHANGES_REQUESTED").commitId(HEAD_SHA).build(),
                PrReviewDto.builder().reviewerLogin("alice").state("APPROVED").commitId(HEAD_SHA).build()
        );

        PrEligibilityResult result = service.evaluateReviews(reviews, "author", HEAD_SHA, policy);

        assertThat(result.isEligible()).isTrue();
        assertThat(result.getValidApprovals()).isEqualTo(1);
    }

    @Test
    void evaluateReviews_changesRequestedBlocksMerge() {
        RepositoryPolicy policy = RepositoryPolicy.builder().minApprovals(1).build();

        List<PrReviewDto> reviews = List.of(
                PrReviewDto.builder().reviewerLogin("alice").state("APPROVED").commitId(HEAD_SHA).build(),
                PrReviewDto.builder().reviewerLogin("bob").state("CHANGES_REQUESTED").commitId(HEAD_SHA).build()
        );

        PrEligibilityResult result = service.evaluateReviews(reviews, "author", HEAD_SHA, policy);

        assertThat(result.isEligible()).isFalse();
        assertThat(result.isHasChangesRequested()).isTrue();
    }

    @Test
    void fetchAndEvaluate_queriesGitHubApiAndEvaluates() {
        when(tokenBroker.getInstallationToken(42L)).thenReturn("ghs_tok");
        mockServer.expect(requestTo("https://api.github.com/repos/infornics/sordian/pulls/7/reviews"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "[{\"user\":{\"login\":\"alice\"},\"state\":\"APPROVED\",\"commit_id\":\"abc123\",\"submitted_at\":\"2026-12-05T10:00:00Z\"}]",
                        MediaType.APPLICATION_JSON));

        RepositoryPolicy policy = RepositoryPolicy.builder().minApprovals(1).build();
        PrEligibilityResult result = service.fetchAndEvaluate(
                42L, "infornics", "sordian", 7, "author", HEAD_SHA, policy);

        assertThat(result.isEligible()).isTrue();
        assertThat(result.getValidApprovals()).isEqualTo(1);
        mockServer.verify();
    }
}
