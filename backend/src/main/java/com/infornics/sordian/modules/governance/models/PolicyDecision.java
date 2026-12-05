package com.infornics.sordian.modules.governance.models;

import lombok.Builder;
import lombok.Value;

/**
 * Deterministic result of evaluating a {@link RefUpdateRequest} against a {@link RepositoryPolicy}.
 */
@Value
@Builder
public class PolicyDecision {

    boolean allowed;
    String reason;
    String matchedPattern;

    public static PolicyDecision allow() {
        return PolicyDecision.builder()
                .allowed(true)
                .build();
    }

    public static PolicyDecision reject(String reason, String matchedPattern) {
        return PolicyDecision.builder()
                .allowed(false)
                .reason(reason)
                .matchedPattern(matchedPattern)
                .build();
    }
}
