package com.infornics.sordian.modules.governance.models;

import java.util.Set;

/**
 * Durable lifecycle states for a Git push attempt.
 */
public enum PushAttemptStatus {
    RECEIVED,
    VALIDATING,
    REJECTED,
    FORWARDING,
    CONFIRMED,
    OUTCOME_UNKNOWN,
    FAILED_RETRYABLE;

    public boolean canTransitionTo(PushAttemptStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case RECEIVED -> next == VALIDATING || next == REJECTED;
            case VALIDATING -> next == REJECTED || next == FORWARDING;
            case FORWARDING -> next == CONFIRMED || next == OUTCOME_UNKNOWN || next == FAILED_RETRYABLE;
            case OUTCOME_UNKNOWN -> next == CONFIRMED || next == FAILED_RETRYABLE;
            case REJECTED, CONFIRMED, FAILED_RETRYABLE -> false;
        };
    }

    public boolean isTerminal() {
        return Set.of(REJECTED, CONFIRMED, FAILED_RETRYABLE).contains(this);
    }
}
