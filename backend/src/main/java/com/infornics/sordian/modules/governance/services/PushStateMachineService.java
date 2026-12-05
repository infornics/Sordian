package com.infornics.sordian.modules.governance.services;

import com.infornics.sordian.modules.governance.models.PushAttempt;
import com.infornics.sordian.modules.governance.models.PushAttemptStatus;
import com.infornics.sordian.modules.governance.models.RefUpdateRequest;
import com.infornics.sordian.modules.governance.models.Repository;
import com.infornics.sordian.modules.governance.repositories.PushAttemptRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages durable state transitions for {@link PushAttempt} records in PostgreSQL.
 */
@Service
@RequiredArgsConstructor
public class PushStateMachineService {

    private final PushAttemptRepository pushAttemptRepository;

    @Transactional
    public PushAttempt recordReceived(Repository repository, String pusherId, RefUpdateRequest request) {
        PushAttempt attempt = PushAttempt.builder()
                .id(UUID.randomUUID())
                .repository(repository)
                .pusherId(pusherId != null && !pusherId.isBlank() ? pusherId : "anonymous")
                .refName(request.getRefName())
                .oldOid(request.getOldOid())
                .newOid(request.getNewOid())
                .status(PushAttemptStatus.RECEIVED.name())
                .durationMs(0L)
                .build();
        return pushAttemptRepository.save(attempt);
    }

    @Transactional
    public PushAttempt transition(
            UUID attemptId,
            PushAttemptStatus targetStatus,
            String rejectionReason,
            long durationMs) {
        PushAttempt attempt = pushAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new IllegalArgumentException("PushAttempt not found: " + attemptId));

        PushAttemptStatus currentStatus = PushAttemptStatus.valueOf(attempt.getStatus());
        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new IllegalStateException(
                    "Invalid PushAttempt state transition: " + currentStatus + " -> " + targetStatus);
        }

        attempt.setStatus(targetStatus.name());
        if (rejectionReason != null) {
            attempt.setRejectionReason(rejectionReason);
        }
        if (durationMs >= 0) {
            attempt.setDurationMs(durationMs);
        }
        return pushAttemptRepository.save(attempt);
    }
}
