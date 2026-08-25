package com.revpilot.optimizer;

import com.revpilot.action.Action;
import com.revpilot.pipeline.NoActionOrigin;
import java.util.Objects;
import java.util.Optional;

/**
 * The action selected by the Optimizer to maximize aggregate ExpectedNetValue under constraints.
 */
public record OptimizationDecision(
        String opportunityId,
        Action selectedAction,
        Optional<NoActionOrigin> noActionOrigin) {

    public OptimizationDecision {
        Objects.requireNonNull(opportunityId, "opportunityId must not be null");
        Objects.requireNonNull(selectedAction, "selectedAction must not be null");
        Objects.requireNonNull(noActionOrigin, "noActionOrigin must not be null");
        
        if (selectedAction != Action.NO_ACTION && noActionOrigin.isPresent()) {
            throw new IllegalArgumentException("noActionOrigin can only be present if selectedAction is NO_ACTION");
        }
        if (selectedAction == Action.NO_ACTION && noActionOrigin.isEmpty()) {
            throw new IllegalArgumentException("noActionOrigin must be present if selectedAction is NO_ACTION");
        }
    }
    
    public static OptimizationDecision forAction(String opportunityId, Action action) {
        if (action == Action.NO_ACTION) {
            throw new IllegalArgumentException("Use noAction method for NO_ACTION");
        }
        return new OptimizationDecision(opportunityId, action, Optional.empty());
    }
    
    public static OptimizationDecision noAction(String opportunityId, NoActionOrigin origin) {
        return new OptimizationDecision(opportunityId, Action.NO_ACTION, Optional.of(origin));
    }
}
