package com.revpilot.guardrails;

import com.revpilot.action.Action;
import com.revpilot.pipeline.NoActionOrigin;
import java.util.Objects;
import java.util.Optional;

/**
 * The final, safely validated action permitted for execution.
 */
public record GuardrailDecision(
        String opportunityId,
        Action validatedAction,
        Optional<NoActionOrigin> noActionOrigin) {

    public GuardrailDecision {
        Objects.requireNonNull(opportunityId, "opportunityId must not be null");
        Objects.requireNonNull(validatedAction, "validatedAction must not be null");
        Objects.requireNonNull(noActionOrigin, "noActionOrigin must not be null");
        
        if (validatedAction != Action.NO_ACTION && noActionOrigin.isPresent()) {
            throw new IllegalArgumentException("noActionOrigin can only be present if validatedAction is NO_ACTION");
        }
        if (validatedAction == Action.NO_ACTION && noActionOrigin.isEmpty()) {
            throw new IllegalArgumentException("noActionOrigin must be present if validatedAction is NO_ACTION");
        }
    }
    
    public static GuardrailDecision approved(String opportunityId, Action action) {
        if (action == Action.NO_ACTION) {
            throw new IllegalArgumentException("Use rejected or passthrough methods for NO_ACTION");
        }
        return new GuardrailDecision(opportunityId, action, Optional.empty());
    }
    
    public static GuardrailDecision rejected(String opportunityId) {
        return new GuardrailDecision(opportunityId, Action.NO_ACTION, Optional.of(NoActionOrigin.GUARDRAIL_ENFORCED));
    }
    
    public static GuardrailDecision passthroughNoAction(String opportunityId, NoActionOrigin origin) {
        return new GuardrailDecision(opportunityId, Action.NO_ACTION, Optional.of(origin));
    }
}
