package com.infornics.sordian.modules.governance.models;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PrReviewDto {
    String reviewerLogin;
    String state;
    String commitId;
    Instant submittedAt;
}
