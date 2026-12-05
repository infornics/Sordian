package com.infornics.sordian.modules.governance.models;

import lombok.Builder;
import lombok.Value;

/**
 * Represents a single reference update submitted for deterministic policy evaluation.
 */
@Value
@Builder
public class RefUpdateRequest {

    public static final String ZERO_OID = "0000000000000000000000000000000000000000";

    String oldOid;
    String newOid;
    String refName;

    @Builder.Default
    boolean fastForward = true;

    public boolean isDelete() {
        return ZERO_OID.equals(newOid);
    }

    public boolean isCreate() {
        return ZERO_OID.equals(oldOid);
    }

    public boolean isBranch() {
        return refName != null && refName.startsWith("refs/heads/");
    }

    public boolean isTag() {
        return refName != null && refName.startsWith("refs/tags/");
    }

    public String getBranchName() {
        if (isBranch()) {
            return refName.substring("refs/heads/".length());
        }
        return refName;
    }
}
