package com.revpilot.eligibility;

import java.util.List;
import java.util.Objects;

public record EligibilityResult(
        String opportunityId,
        List<CandidateAction> eligibleActions) {

    public EligibilityResult {
        Objects.requireNonNull(opportunityId, "opportunityId must not be null");
        Objects.requireNonNull(eligibleActions, "eligibleActions must not be null");
        eligibleActions = List.copyOf(eligibleActions);
    }
}
