package com.infornics.sordian.modules.governance.controllers;

import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import com.infornics.sordian.modules.governance.services.PrMergeExecutorService;
import com.infornics.sordian.modules.governance.services.PrMergeExecutorService.PrMergeResult;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlled PR merge endpoint enforcing Sordian's review eligibility and anti-TOCTOU checks.
 */
@RestController
@RequestMapping("/api/v1/repos/{owner}/{repo}/pulls/{pullNumber}/merge")
@RequiredArgsConstructor
public class PrMergeController {

    private final PrMergeExecutorService mergeExecutorService;

    @PostMapping
    public ResponseEntity<PrMergeResult> mergePullRequest(
            @PathVariable String owner,
            @PathVariable String repo,
            @PathVariable int pullNumber,
            @RequestBody MergeRequest request) {

        RepositoryPolicy policy = RepositoryPolicy.builder()
                .minApprovals(request.getMinApprovals() != null ? request.getMinApprovals() : 1)
                .allowAuthorApproval(request.isAllowAuthorApproval())
                .build();

        PrMergeResult result = mergeExecutorService.executeMerge(
                request.getInstallationId(),
                owner,
                repo,
                pullNumber,
                request.getExpectedHeadSha(),
                request.getPrAuthorLogin(),
                policy,
                request.getMergeMethod());

        if (!result.isMerged()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
        }
        return ResponseEntity.ok(result);
    }

    @Data
    public static class MergeRequest {
        private long installationId;
        private String expectedHeadSha;
        private String prAuthorLogin;
        private Integer minApprovals;
        private boolean allowAuthorApproval;
        private String mergeMethod;
    }
}
