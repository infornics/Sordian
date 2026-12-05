package com.infornics.sordian.modules.governance.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.infornics.sordian.modules.governance.models.Organization;
import com.infornics.sordian.modules.governance.models.PushAttempt;
import com.infornics.sordian.modules.governance.models.PushAttemptStatus;
import com.infornics.sordian.modules.governance.models.RefUpdateRequest;
import com.infornics.sordian.modules.governance.models.Repository;
import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
import com.infornics.sordian.modules.governance.repositories.OrganizationRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(PushStateMachineService.class)
class PushStateMachineServiceTest {

    @Autowired
    private PushStateMachineService stateMachineService;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private GitRepositoryRepository gitRepositoryRepository;

    private Repository testRepo;

    @BeforeEach
    void setUp() {
        Organization org = organizationRepository.save(Organization.builder()
                .id(UUID.randomUUID())
                .slug("infornics-test")
                .name("Infornics Test")
                .build());
        testRepo = gitRepositoryRepository.save(Repository.builder()
                .id(UUID.randomUUID())
                .organization(org)
                .githubRepoId(1001L)
                .name("core-api")
                .build());
    }

    @Test
    void lifecycle_receivedToConfirmed_succeeds() {
        RefUpdateRequest req = RefUpdateRequest.builder()
                .oldOid("1111111111111111111111111111111111111111")
                .newOid("2222222222222222222222222222222222222222")
                .refName("refs/heads/feature/auth")
                .build();

        PushAttempt attempt = stateMachineService.recordReceived(testRepo, "rachit", req);
        assertThat(attempt.getStatus()).isEqualTo("RECEIVED");

        attempt = stateMachineService.transition(attempt.getId(), PushAttemptStatus.VALIDATING, null, 10L);
        assertThat(attempt.getStatus()).isEqualTo("VALIDATING");

        attempt = stateMachineService.transition(attempt.getId(), PushAttemptStatus.FORWARDING, null, 25L);
        assertThat(attempt.getStatus()).isEqualTo("FORWARDING");

        attempt = stateMachineService.transition(attempt.getId(), PushAttemptStatus.CONFIRMED, null, 120L);
        assertThat(attempt.getStatus()).isEqualTo("CONFIRMED");
        assertThat(attempt.getDurationMs()).isEqualTo(120L);
    }

    @Test
    void lifecycle_validatingToRejected_recordsReason() {
        RefUpdateRequest req = RefUpdateRequest.builder()
                .oldOid("1111111111111111111111111111111111111111")
                .newOid("2222222222222222222222222222222222222222")
                .refName("refs/heads/main")
                .build();

        PushAttempt attempt = stateMachineService.recordReceived(testRepo, "rachit", req);
        stateMachineService.transition(attempt.getId(), PushAttemptStatus.VALIDATING, null, 5L);
        attempt = stateMachineService.transition(
                attempt.getId(), PushAttemptStatus.REJECTED, "Protected branch", 15L);

        assertThat(attempt.getStatus()).isEqualTo("REJECTED");
        assertThat(attempt.getRejectionReason()).isEqualTo("Protected branch");
    }

    @Test
    void lifecycle_invalidTransition_throwsIllegalStateException() {
        RefUpdateRequest req = RefUpdateRequest.builder()
                .oldOid("1111111111111111111111111111111111111111")
                .newOid("2222222222222222222222222222222222222222")
                .refName("refs/heads/feature/x")
                .build();

        PushAttempt attempt = stateMachineService.recordReceived(testRepo, "rachit", req);
        UUID attemptId = attempt.getId();

        assertThatThrownBy(() -> stateMachineService.transition(attemptId, PushAttemptStatus.CONFIRMED, null, 10L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("RECEIVED -> CONFIRMED");
    }
}
