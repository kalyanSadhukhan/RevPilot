package com.revpilot.guardrails;

import com.revpilot.action.Action;
import com.revpilot.history.InterventionHistory;
import com.revpilot.history.InterventionRecord;
import com.revpilot.intake.Opportunity;
import com.revpilot.optimizer.OptimizationDecision;

import java.util.List;

/**
 * Independently validates optimizer output. Never re-optimizes.
 */
public class GuardrailEngine {

    private final InterventionHistory interventionHistory;

    public GuardrailEngine(InterventionHistory interventionHistory) {
        this.interventionHistory = interventionHistory;
    }

    public GuardrailDecision validate(OptimizationDecision decision, Opportunity opportunity) {
        if (decision.selectedAction() == Action.NO_ACTION) {
            // NO_ACTION is always safe
            return GuardrailDecision.passthroughNoAction(
                    decision.opportunityId(), 
                    decision.noActionOrigin().orElseThrow());
        }

        // Fetch history. If this fails, it throws an exception (Component failure).
        List<InterventionRecord> history = interventionHistory.getHistoryForCustomer(opportunity.customerId());

        // Hard Guardrail: Max 2 interventions per customer across history (simple stub rule)
        if (history.size() >= 2) {
            return GuardrailDecision.rejected(decision.opportunityId());
        }

        return GuardrailDecision.approved(decision.opportunityId(), decision.selectedAction());
    }
}
