package com.revpilot.eligibility;

import com.revpilot.action.Action;
import java.util.Objects;

/**
 * An action that has passed basic business eligibility rules for a specific opportunity.
 */
public record CandidateAction(
        String opportunityId,
        Action actionId) {
        
    public CandidateAction {
        Objects.requireNonNull(opportunityId, "opportunityId must not be null");
        Objects.requireNonNull(actionId, "actionId must not be null");
    }
}
