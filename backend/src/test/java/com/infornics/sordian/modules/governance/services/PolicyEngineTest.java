package com.infornics.sordian.modules.governance.services;

import static org.assertj.core.api.Assertions.assertThat;

import com.infornics.sordian.modules.governance.models.BatchPolicyDecision;
import com.infornics.sordian.modules.governance.models.PolicyDecision;
import com.infornics.sordian.modules.governance.models.RefUpdateRequest;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PolicyEngineTest {

    private static final String OID_1 = "1111111111111111111111111111111111111111";
    private static final String OID_2 = "2222222222222222222222222222222222222222";

    private PolicyEngine policyEngine;

    @BeforeEach
    void setUp() {
        policyEngine = new PolicyEngine();
    }

    static Stream<Arguments> patternMatchingCases() {
        return Stream.of(
                // Exact matches
                Arguments.of("main,master,release/*", "refs/heads/main", false, "main"),
                Arguments.of("main,master,release/*", "refs/heads/master", false, "master"),
                Arguments.of("main,master,release/*", "refs/heads/main-backup", true, null),
                Arguments.of("main,master,release/*", "refs/heads/develop", true, null),
                Arguments.of("main, master , develop", "refs/heads/develop", false, "develop"),

                // Single-segment wildcard (*)
                Arguments.of("release/*", "refs/heads/release/v1.0", false, "release/*"),
                Arguments.of("release/*", "refs/heads/release/2026-12", false, "release/*"),
                Arguments.of("release/*", "refs/heads/release/v1/hotfix", true, null),
                Arguments.of("release/*", "refs/heads/releases/v1.0", true, null),
                Arguments.of("feat-*", "refs/heads/feat-123", false, "feat-*"),
                Arguments.of("feat-*", "refs/heads/feat-123/sub", true, null),
                Arguments.of("hotfix-*", "refs/heads/hotfix-", false, "hotfix-*"),

                // Multi-segment wildcard (**)
                Arguments.of("release/**", "refs/heads/release/v1.0", false, "release/**"),
                Arguments.of("release/**", "refs/heads/release/v1/hotfix", false, "release/**"),
                Arguments.of("release/**", "refs/heads/release/a/b/c", false, "release/**"),
                Arguments.of("**/protected", "refs/heads/team/protected", false, "**/protected"),
                Arguments.of("**/protected", "refs/heads/a/b/protected", false, "**/protected"),
                Arguments.of("**/protected", "refs/heads/team/other", true, null),

                // Single-character wildcard (?)
                Arguments.of("v?.0", "refs/heads/v1.0", false, "v?.0"),
                Arguments.of("v?.0", "refs/heads/v2.0", false, "v?.0"),
                Arguments.of("v?.0", "refs/heads/v10.0", true, null),

                // Full refs/heads/ prefix in pattern
                Arguments.of("refs/heads/main", "refs/heads/main", false, "refs/heads/main"),
                Arguments.of("refs/heads/release/*", "refs/heads/release/1.0", false, "refs/heads/release/*"),
                Arguments.of("refs/heads/main", "refs/heads/develop", true, null),

                // Regex metacharacters escaped properly
                Arguments.of("v1.0+build", "refs/heads/v1.0+build", false, "v1.0+build"),
                Arguments.of("v1.0+build", "refs/heads/v1x0+build", true, null),
                Arguments.of("fix(core)", "refs/heads/fix(core)", false, "fix(core)"),

                // Tags are not branches, so branch protection does not block them
                Arguments.of("main,master,release/*", "refs/tags/main", true, null),
                Arguments.of("main,master,release/*", "refs/tags/v1.0.0", true, null),
                Arguments.of("*", "refs/tags/v1.0.0", true, null),

                // Empty/blank patterns allow all branches
                Arguments.of("", "refs/heads/main", true, null),
                Arguments.of("   ", "refs/heads/main", true, null)
        );
    }

    @ParameterizedTest
    @MethodSource("patternMatchingCases")
    void evaluatePush_patternMatching(String patterns, String refName, boolean expectedAllowed, String expectedMatchedPattern) {
        RepositoryPolicy policy = RepositoryPolicy.builder()
                .protectedBranchPatterns(patterns)
                .build();
        RefUpdateRequest request = RefUpdateRequest.builder()
                .oldOid(OID_1)
                .newOid(OID_2)
                .refName(refName)
                .fastForward(true)
                .build();

        PolicyDecision decision = policyEngine.evaluatePush(policy, request);

        assertThat(decision.isAllowed()).isEqualTo(expectedAllowed);
        assertThat(decision.getMatchedPattern()).isEqualTo(expectedMatchedPattern);
        if (!expectedAllowed) {
            assertThat(decision.getReason()).isEqualTo(PolicyEngine.PROTECTED_BRANCH_REJECTION_REASON);
        }
    }

    @Test
    void evaluatePush_branchCreationOnUnprotectedBranch_allowed() {
        RepositoryPolicy policy = RepositoryPolicy.builder().build();
        RefUpdateRequest request = RefUpdateRequest.builder()
                .oldOid(RefUpdateRequest.ZERO_OID)
                .newOid(OID_2)
                .refName("refs/heads/feature/new-api")
                .fastForward(true)
                .build();

        PolicyDecision decision = policyEngine.evaluatePush(policy, request);

        assertThat(decision.isAllowed()).isTrue();
    }

    @Test
    void evaluatePush_branchCreationOnProtectedBranch_rejected() {
        RepositoryPolicy policy = RepositoryPolicy.builder().build();
        RefUpdateRequest request = RefUpdateRequest.builder()
                .oldOid(RefUpdateRequest.ZERO_OID)
                .newOid(OID_2)
                .refName("refs/heads/release/v2.0")
                .fastForward(true)
                .build();

        PolicyDecision decision = policyEngine.evaluatePush(policy, request);

        assertThat(decision.isAllowed()).isFalse();
        assertThat(decision.getReason()).isEqualTo(PolicyEngine.PROTECTED_BRANCH_REJECTION_REASON);
        assertThat(decision.getMatchedPattern()).isEqualTo("release/*");
    }

    @Test
    void evaluatePush_branchDeletionForbidden_rejected() {
        RepositoryPolicy policy = RepositoryPolicy.builder()
                .allowBranchDeletion(false)
                .build();
        RefUpdateRequest request = RefUpdateRequest.builder()
                .oldOid(OID_1)
                .newOid(RefUpdateRequest.ZERO_OID)
                .refName("refs/heads/feature/old")
                .build();

        PolicyDecision decision = policyEngine.evaluatePush(policy, request);

        assertThat(decision.isAllowed()).isFalse();
        assertThat(decision.getReason()).isEqualTo(PolicyEngine.BRANCH_DELETION_REJECTION_REASON);
    }

    @Test
    void evaluatePush_branchDeletionAllowed_allowed() {
        RepositoryPolicy policy = RepositoryPolicy.builder()
                .allowBranchDeletion(true)
                .build();
        RefUpdateRequest request = RefUpdateRequest.builder()
                .oldOid(OID_1)
                .newOid(RefUpdateRequest.ZERO_OID)
                .refName("refs/heads/feature/old")
                .build();

        PolicyDecision decision = policyEngine.evaluatePush(policy, request);

        assertThat(decision.isAllowed()).isTrue();
    }

    @Test
    void evaluatePush_nonFastForwardWhenLinearHistoryEnforced_rejected() {
        RepositoryPolicy policy = RepositoryPolicy.builder()
                .enforceLinearHistory(true)
                .build();
        RefUpdateRequest request = RefUpdateRequest.builder()
                .oldOid(OID_1)
                .newOid(OID_2)
                .refName("refs/heads/feature/rebase")
                .fastForward(false)
                .build();

        PolicyDecision decision = policyEngine.evaluatePush(policy, request);

        assertThat(decision.isAllowed()).isFalse();
        assertThat(decision.getReason()).isEqualTo(PolicyEngine.NON_FAST_FORWARD_REJECTION_REASON);
    }

    @Test
    void evaluatePush_nonFastForwardWhenLinearHistoryDisabled_allowed() {
        RepositoryPolicy policy = RepositoryPolicy.builder()
                .enforceLinearHistory(false)
                .build();
        RefUpdateRequest request = RefUpdateRequest.builder()
                .oldOid(OID_1)
                .newOid(OID_2)
                .refName("refs/heads/feature/rebase")
                .fastForward(false)
                .build();

        PolicyDecision decision = policyEngine.evaluatePush(policy, request);

        assertThat(decision.isAllowed()).isTrue();
    }

    @Test
    void evaluatePush_nullPolicyOrRequest_rejected() {
        RefUpdateRequest validRequest = RefUpdateRequest.builder()
                .oldOid(OID_1)
                .newOid(OID_2)
                .refName("refs/heads/feature/test")
                .build();
        RepositoryPolicy validPolicy = RepositoryPolicy.builder().build();

        assertThat(policyEngine.evaluatePush(null, validRequest).isAllowed()).isFalse();
        assertThat(policyEngine.evaluatePush(validPolicy, null).isAllowed()).isFalse();
        assertThat(policyEngine.evaluatePush(validPolicy, RefUpdateRequest.builder().build()).isAllowed()).isFalse();
    }

    @Test
    void evaluatePushBatch_allAllowed_returnsAllowed() {
        RepositoryPolicy policy = RepositoryPolicy.builder().build();
        List<RefUpdateRequest> requests = List.of(
                RefUpdateRequest.builder().oldOid(OID_1).newOid(OID_2).refName("refs/heads/feature/a").build(),
                RefUpdateRequest.builder().oldOid(OID_1).newOid(OID_2).refName("refs/heads/feature/b").build(),
                RefUpdateRequest.builder().oldOid(RefUpdateRequest.ZERO_OID).newOid(OID_2).refName("refs/tags/v1.0.0").build()
        );

        BatchPolicyDecision decision = policyEngine.evaluatePushBatch(policy, requests);

        assertThat(decision.isAllowed()).isTrue();
        assertThat(decision.getResults()).hasSize(3);
        assertThat(decision.getRejectedResults()).isEmpty();
    }

    @Test
    void evaluatePushBatch_oneRejected_abortsEntireTransaction() {
        RepositoryPolicy policy = RepositoryPolicy.builder().build();
        List<RefUpdateRequest> requests = List.of(
                RefUpdateRequest.builder().oldOid(OID_1).newOid(OID_2).refName("refs/heads/feature/a").build(),
                RefUpdateRequest.builder().oldOid(OID_1).newOid(OID_2).refName("refs/heads/main").build(),
                RefUpdateRequest.builder().oldOid(OID_1).newOid(OID_2).refName("refs/heads/feature/b").build()
        );

        BatchPolicyDecision decision = policyEngine.evaluatePushBatch(policy, requests);

        assertThat(decision.isAllowed()).isFalse();
        assertThat(decision.getSummaryReason()).contains("1 of 3 ref(s) failed");
        assertThat(decision.getResults()).hasSize(3);
        assertThat(decision.getRejectedResults()).hasSize(1);
        assertThat(decision.getRejectedResults().get(0).getRequest().getRefName()).isEqualTo("refs/heads/main");
    }

    @Test
    void evaluatePushBatch_multipleRejected_reportsAllFailures() {
        RepositoryPolicy policy = RepositoryPolicy.builder().allowBranchDeletion(false).build();
        List<RefUpdateRequest> requests = List.of(
                RefUpdateRequest.builder().oldOid(OID_1).newOid(OID_2).refName("refs/heads/main").build(),
                RefUpdateRequest.builder().oldOid(OID_1).newOid(RefUpdateRequest.ZERO_OID).refName("refs/heads/feature/old").build()
        );

        BatchPolicyDecision decision = policyEngine.evaluatePushBatch(policy, requests);

        assertThat(decision.isAllowed()).isFalse();
        assertThat(decision.getSummaryReason()).contains("2 of 2 ref(s) failed");
        assertThat(decision.getRejectedResults()).hasSize(2);
    }

    @Test
    void evaluatePushBatch_emptyOrNull_rejected() {
        RepositoryPolicy policy = RepositoryPolicy.builder().build();

        assertThat(policyEngine.evaluatePushBatch(policy, List.of()).isAllowed()).isFalse();
        assertThat(policyEngine.evaluatePushBatch(policy, null).isAllowed()).isFalse();
    }
}
