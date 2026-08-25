package com.revpilot.optimizer;

import com.revpilot.action.Action;
import com.revpilot.action.ActionConfiguration;
import com.revpilot.economics.EconomicEstimate;
import com.revpilot.pipeline.NoActionOrigin;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Evaluates candidate actions to allocate the best actions across a decision window.
 */
public class PolicyOptimizer {

    // A small numerical tolerance to avoid floating point strict equality issues in BigDecimal.
    // Spec allows numerical tolerance for ties. We use 1e-6 as a standard for currency/probabilities.
    private static final BigDecimal EPSILON = new BigDecimal("0.000001");

    /**
     * For a single opportunity (simplification for MVP without batch-level budget constraints),
     * allocate the highest net-value action.
     * In the real batch, this would run a linear program or greedy knapsack. For the single-opportunity MVP slice,
     * it evaluates the rules directly.
     */
    public OptimizationDecision optimizeSingleOpportunity(String opportunityId, List<EconomicEstimate> candidates) {
        if (candidates.isEmpty()) {
            return OptimizationDecision.noAction(opportunityId, NoActionOrigin.FAILURE_SAFE);
        }

        // Filter out actions with ExpectedNetValue <= 0 and NO_ACTION itself (which is implicitly handled)
        Optional<EconomicEstimate> bestPositiveAction = candidates.stream()
                .filter(est -> est.expectedNetValue().compareTo(BigDecimal.ZERO) > 0)
                .max(tieBreakerComparator());

        if (bestPositiveAction.isEmpty()) {
            // All available actions are <= 0 ENV (or none were provided)
            return OptimizationDecision.noAction(opportunityId, NoActionOrigin.OPTIMIZER_SELECTED);
        }

        return OptimizationDecision.forAction(
                opportunityId, 
                bestPositiveAction.get().actionConfiguration().action()
        );
    }

    /**
     * Deterministic Tie-Breaker:
     * 1. Maximize ExpectedNetValue
     * 2. Minimize ExpectedActionCost
     * 3. Action policy priority (higher int = higher priority)
     * 4. Stable action identifier ordering
     */
    private Comparator<EconomicEstimate> tieBreakerComparator() {
        return (e1, e2) -> {
            // 1. ExpectedNetValue
            int envCompare = e1.expectedNetValue().compareTo(e2.expectedNetValue());
            // If they differ by more than EPSILON, they are not tied
            if (e1.expectedNetValue().subtract(e2.expectedNetValue()).abs().compareTo(EPSILON) > 0) {
                return envCompare;
            }

            // 2. Minimize ExpectedActionCost (lower is better, so reverse compare)
            int costCompare = e2.expectedActionCost().compareTo(e1.expectedActionCost());
            if (e1.expectedActionCost().subtract(e2.expectedActionCost()).abs().compareTo(EPSILON) > 0) {
                return costCompare;
            }

            ActionConfiguration c1 = e1.actionConfiguration();
            ActionConfiguration c2 = e2.actionConfiguration();

            // 3. Action priority
            int priorityCompare = Integer.compare(c1.priority(), c2.priority());
            if (priorityCompare != 0) {
                return priorityCompare;
            }

            // 4. Stable action identifier ordering
            return c1.action().name().compareTo(c2.action().name());
        };
    }
}
