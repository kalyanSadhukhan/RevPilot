package com.revpilot.economics;

import com.revpilot.action.ActionConfiguration;
import com.revpilot.counterfactual.UpliftEstimate;
import com.revpilot.intake.Opportunity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates the canonical economic expectations according to RevPilot specs.
 */
public class EconomicValuationEngine {

    /**
     * ExpectedIncrementalRevenue(i,a) = EstimatedUplift(i,a) * EligibleRevenue(i)
     * ExpectedNetValue(i,a) = ExpectedIncrementalRevenue(i,a) - ExpectedActionCost(i,a)
     */
    public EconomicEstimate calculateEconomicValue(
            Opportunity opportunity,
            ActionConfiguration config,
            UpliftEstimate upliftEstimate) {

        BigDecimal expectedIncrementalRevenue = upliftEstimate.estimatedUplift()
                .multiply(opportunity.eligibleRevenue());

        BigDecimal expectedActionCost = calculateExpectedCost(config, upliftEstimate);

        BigDecimal expectedNetValue = expectedIncrementalRevenue.subtract(expectedActionCost);

        return new EconomicEstimate(
                opportunity.opportunityId(),
                config,
                expectedIncrementalRevenue,
                expectedActionCost,
                expectedNetValue
        );
    }

    /**
     * For discount actions: DiscountAmount * P(success | X_i, a)
     * For non-discount actions: configured action cost
     */
    private BigDecimal calculateExpectedCost(ActionConfiguration config, UpliftEstimate uplift) {
        if (config.isDiscountAction()) {
            return config.discountAmount().multiply(uplift.successProbabilityGivenTreatment());
        }
        return config.configuredCost();
    }
}
