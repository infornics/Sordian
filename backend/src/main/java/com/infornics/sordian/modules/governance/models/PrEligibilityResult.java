package com.infornics.sordian.modules.governance.models;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PrEligibilityResult {
    boolean eligible;
    int validApprovals;
    int requiredApprovals;
    boolean hasChangesRequested;
    String reason;
}
