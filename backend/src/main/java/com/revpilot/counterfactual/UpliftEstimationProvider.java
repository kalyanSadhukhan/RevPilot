package com.revpilot.counterfactual;

import com.revpilot.features.FeatureContext;
import java.util.Optional;

/**
 * Interface representing the production Counterfactual Engine abstraction.
 */
public interface UpliftEstimationProvider {
    /**
     * Estimates uplift for the given FeatureContext.
     * @return Empty Optional if the uplift cannot be estimated (representing item-level missing uplift failure).
     */
    Optional<UpliftEstimate> estimateUplift(FeatureContext context);
}
