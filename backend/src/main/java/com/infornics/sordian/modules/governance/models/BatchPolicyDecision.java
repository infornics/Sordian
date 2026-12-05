package com.infornics.sordian.modules.governance.models;

import java.util.List;
import lombok.Builder;
import lombok.Value;

/**
 * Atomic policy evaluation result for a multi-ref Git push transaction.
 * If any single ref fails policy, {@code allowed} is {@code false} and the entire transaction must be aborted.
 */
@Value
@Builder
public class BatchPolicyDecision {

    boolean allowed;
    String summaryReason;
    List<RefPolicyResult> results;

    public List<RefPolicyResult> getRejectedResults() {
        if (results == null) {
            return List.of();
        }
        return results.stream()
                .filter(r -> !r.getDecision().isAllowed())
                .toList();
    }

    @Value
    @Builder
    public static class RefPolicyResult {
        RefUpdateRequest request;
        PolicyDecision decision;
    }
}
