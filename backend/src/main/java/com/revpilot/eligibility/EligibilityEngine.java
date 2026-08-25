package com.revpilot.eligibility;

import com.revpilot.action.Action;
import com.revpilot.intake.Opportunity;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Basic rule engine filtering invalid actions.
 */
public class EligibilityEngine {
    
    /**
     * For Phase 1, simply return all configured actions as eligible.
     * In a real implementation, this would evaluate business rules to filter out ineligible ones.
     */
    public EligibilityResult evaluate(Opportunity opportunity) {
        List<CandidateAction> actions = Arrays.stream(Action.values())
            .map(action -> new CandidateAction(opportunity.opportunityId(), action))
            .collect(Collectors.toList());
            
        return new EligibilityResult(opportunity.opportunityId(), actions);
    }
}
