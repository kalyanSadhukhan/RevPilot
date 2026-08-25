package com.revpilot.counterfactual;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * The estimated causal effect of taking a specific action vs NO_ACTION.
 * Preserves the canonical Uncertainty interval representation [uplift_lower, uplift_upper].
 */
public record UpliftEstimate(
        BigDecimal estimatedUplift,
        BigDecimal upliftLower,
        BigDecimal upliftUpper,
        BigDecimal successProbabilityGivenTreatment) {

    public UpliftEstimate {
        Objects.requireNonNull(estimatedUplift, "estimatedUplift must not be null");
        Objects.requireNonNull(successProbabilityGivenTreatment, "successProbabilityGivenTreatment must not be null");
    }

    /**
     * Safely access lower bound or trigger TBD blocker exception if missing.
     */
    public BigDecimal getUpliftLowerOrThrow() {
        if (upliftLower == null) {
            throw new MissingUncertaintyException("Missing upliftLower - TBD blocker for uncertainty representation");
        }
        return upliftLower;
    }

    /**
     * Safely access upper bound or trigger TBD blocker exception if missing.
     */
    public BigDecimal getUpliftUpperOrThrow() {
        if (upliftUpper == null) {
            throw new MissingUncertaintyException("Missing upliftUpper - TBD blocker for uncertainty representation");
        }
        return upliftUpper;
    }

    public BigDecimal getUncertaintyWidth() {
        return getUpliftUpperOrThrow().subtract(getUpliftLowerOrThrow());
    }
}
