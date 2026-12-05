package com.infornics.sordian.modules.governance.services;

import com.infornics.sordian.modules.governance.models.BatchPolicyDecision;
import com.infornics.sordian.modules.governance.models.BatchPolicyDecision.RefPolicyResult;
import com.infornics.sordian.modules.governance.models.PolicyDecision;
import com.infornics.sordian.modules.governance.models.RefUpdateRequest;
import com.infornics.sordian.modules.governance.models.RepositoryPolicy;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Pure deterministic policy evaluator for Git reference updates.
 * Evaluates branch protection globs, branch deletion rules, and linear history constraints
 * without any external I/O or side effects.
 */
@Component
public class PolicyEngine {

    public static final String PROTECTED_BRANCH_REJECTION_REASON =
            "Direct pushes to protected branches are forbidden. Please submit a Pull Request.";
    public static final String BRANCH_DELETION_REJECTION_REASON =
            "Branch deletion is forbidden by repository policy.";
    public static final String NON_FAST_FORWARD_REJECTION_REASON =
            "Force pushes (non-fast-forward updates) are forbidden by repository policy.";

    /**
     * Evaluates a single reference update against the given repository policy.
     *
     * @param policy  the repository policy to enforce
     * @param request the proposed reference update
     * @return a deterministic {@link PolicyDecision}
     */
    public PolicyDecision evaluatePush(RepositoryPolicy policy, RefUpdateRequest request) {
        if (policy == null) {
            return PolicyDecision.reject("Repository policy is missing.", null);
        }
        if (request == null || request.getRefName() == null || request.getRefName().isBlank()) {
            return PolicyDecision.reject("Reference update request or refName is missing.", null);
        }

        if (request.isBranch()) {
            String branchName = request.getBranchName();
            String matchedPattern = findMatchingProtectedPattern(policy.getProtectedBranchPatterns(), branchName, request.getRefName());
            if (matchedPattern != null) {
                return PolicyDecision.reject(PROTECTED_BRANCH_REJECTION_REASON, matchedPattern);
            }

            if (request.isDelete() && !policy.isAllowBranchDeletion()) {
                return PolicyDecision.reject(BRANCH_DELETION_REJECTION_REASON, "allow_branch_deletion=false");
            }
        }

        if (policy.isEnforceLinearHistory()
                && !request.isCreate()
                && !request.isDelete()
                && !request.isFastForward()) {
            return PolicyDecision.reject(NON_FAST_FORWARD_REJECTION_REASON, "enforce_linear_history=true");
        }

        return PolicyDecision.allow();
    }

    /**
     * Atomically evaluates all reference updates in a single push transaction.
     * Every ref is evaluated; if any ref is rejected, the entire batch is rejected
     * so that no ref is forwarded upstream.
     *
     * @param policy   the repository policy to enforce
     * @param requests the list of proposed reference updates in the transaction
     * @return a {@link BatchPolicyDecision} containing per-ref results and overall verdict
     */
    public BatchPolicyDecision evaluatePushBatch(RepositoryPolicy policy, List<RefUpdateRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return BatchPolicyDecision.builder()
                    .allowed(false)
                    .summaryReason("No reference updates provided.")
                    .results(List.of())
                    .build();
        }

        List<RefPolicyResult> results = requests.stream()
                .map(req -> RefPolicyResult.builder()
                        .request(req)
                        .decision(evaluatePush(policy, req))
                        .build())
                .toList();

        long rejectedCount = results.stream()
                .filter(r -> !r.getDecision().isAllowed())
                .count();

        if (rejectedCount > 0) {
            return BatchPolicyDecision.builder()
                    .allowed(false)
                    .summaryReason(String.format(
                            "Atomic push aborted: %d of %d ref(s) failed policy evaluation.",
                            rejectedCount, results.size()))
                    .results(results)
                    .build();
        }

        return BatchPolicyDecision.builder()
                .allowed(true)
                .results(results)
                .build();
    }

    private String findMatchingProtectedPattern(String patternsCsv, String branchName, String fullRefName) {
        if (patternsCsv == null || patternsCsv.isBlank()) {
            return null;
        }
        List<String> patterns = Arrays.stream(patternsCsv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        for (String glob : patterns) {
            String target = glob.startsWith("refs/heads/") ? fullRefName : branchName;
            if (matchesGlob(glob, target)) {
                return glob;
            }
        }
        return null;
    }

    private boolean matchesGlob(String glob, String target) {
        if (target == null) {
            return false;
        }
        String regex = globToRegex(glob);
        return Pattern.matches(regex, target);
    }

    /**
     * Converts a branch glob pattern (supporting {@code **}, {@code *}, and {@code ?}) into a Java regex.
     */
    private String globToRegex(String glob) {
        StringBuilder regex = new StringBuilder("^");
        int i = 0;
        while (i < glob.length()) {
            char c = glob.charAt(i);
            if (c == '*') {
                if (i + 1 < glob.length() && glob.charAt(i + 1) == '*') {
                    regex.append(".*");
                    i += 2;
                } else {
                    regex.append("[^/]*");
                    i++;
                }
            } else if (c == '?') {
                regex.append("[^/]");
                i++;
            } else {
                if ("\\.[]{}()+-^$|".indexOf(c) >= 0) {
                    regex.append('\\');
                }
                regex.append(c);
                i++;
            }
        }
        regex.append("$");
        return regex.toString();
    }
}
