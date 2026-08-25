package com.revpilot.counterfactual;

import com.revpilot.action.Action;
import com.revpilot.features.FeatureContext;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * In-memory deterministic stub for Phase 1 vertical slice.
 */
public class StubUpliftEstimationProvider implements UpliftEstimationProvider {

    @Override
    public Optional<UpliftEstimate> estimateUplift(FeatureContext context) {
        Action action = context.candidateAction().actionId();
        
        // Simple deterministic rules based on action for testing
        if (action == Action.DISCOUNT) {
            return Optional.of(new UpliftEstimate(
                    new BigDecimal("0.15"), // 15% uplift
                    new BigDecimal("0.10"), 
                    new BigDecimal("0.20"),
                    new BigDecimal("0.40")  // success prob given treatment
            ));
        } else if (action == Action.RETRY) {
            return Optional.of(new UpliftEstimate(
                    new BigDecimal("0.05"), // 5% uplift
                    new BigDecimal("0.01"), 
                    new BigDecimal("0.09"),
                    new BigDecimal("0.10")  // success prob given treatment
            ));
        } else if (action == Action.WHATSAPP) {
            return Optional.of(new UpliftEstimate(
                    new BigDecimal("0.08"),
                    new BigDecimal("0.04"), 
                    new BigDecimal("0.12"),
                    new BigDecimal("0.25")
            ));
        } else if (action == Action.NO_ACTION) {
            return Optional.of(new UpliftEstimate(
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    new BigDecimal("0.05") // baseline
            ));
        }
        
        // Fallback for PAYMENT_LINK
        return Optional.of(new UpliftEstimate(
                    new BigDecimal("0.02"),
                    new BigDecimal("0.00"), 
                    new BigDecimal("0.04"),
                    new BigDecimal("0.05")
        ));
    }
}
