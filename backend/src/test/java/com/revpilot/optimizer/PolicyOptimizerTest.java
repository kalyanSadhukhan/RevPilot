package com.revpilot.optimizer;

import com.revpilot.action.Action;
import com.revpilot.action.ActionConfiguration;
import com.revpilot.economics.EconomicEstimate;
import com.revpilot.pipeline.NoActionOrigin;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PolicyOptimizerTest {

    private final PolicyOptimizer optimizer = new PolicyOptimizer();

    @Test
    void shouldSelectHighestENV() {
        EconomicEstimate e1 = createEstimate(Action.RETRY, "5.00", "1.00", 1);
        EconomicEstimate e2 = createEstimate(Action.WHATSAPP, "10.00", "2.00", 1);
        
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity("opp-1", List.of(e1, e2));
        
        assertThat(decision.selectedAction()).isEqualTo(Action.WHATSAPP);
        assertThat(decision.noActionOrigin()).isEmpty();
    }

    @Test
    void shouldSelectNoActionWhenNegativeENV() {
        EconomicEstimate e1 = createEstimate(Action.RETRY, "-2.00", "1.00", 1);
        EconomicEstimate e2 = createEstimate(Action.WHATSAPP, "-0.50", "2.00", 1);
        
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity("opp-1", List.of(e1, e2));
        
        assertThat(decision.selectedAction()).isEqualTo(Action.NO_ACTION);
        assertThat(decision.noActionOrigin()).contains(NoActionOrigin.OPTIMIZER_SELECTED);
    }

    @Test
    void shouldSelectNoActionWhenZeroENV() {
        EconomicEstimate e1 = createEstimate(Action.RETRY, "0.00", "1.00", 1);
        
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity("opp-1", List.of(e1));
        
        assertThat(decision.selectedAction()).isEqualTo(Action.NO_ACTION);
        assertThat(decision.noActionOrigin()).contains(NoActionOrigin.OPTIMIZER_SELECTED);
    }

    @Test
    void shouldTieBreakOnCost() {
        // Same ENV (10), e2 has lower cost
        EconomicEstimate e1 = createEstimate(Action.RETRY, "10.00", "2.00", 1);
        EconomicEstimate e2 = createEstimate(Action.WHATSAPP, "10.00", "1.00", 1);
        
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity("opp-1", List.of(e1, e2));
        
        assertThat(decision.selectedAction()).isEqualTo(Action.WHATSAPP);
    }

    @Test
    void shouldTieBreakOnPriority() {
        // Same ENV, same cost, different priority (higher priority wins)
        EconomicEstimate e1 = createEstimate(Action.RETRY, "10.00", "1.00", 1);
        EconomicEstimate e2 = createEstimate(Action.WHATSAPP, "10.00", "1.00", 2);
        
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity("opp-1", List.of(e1, e2));
        
        assertThat(decision.selectedAction()).isEqualTo(Action.WHATSAPP);
    }

    @Test
    void shouldTieBreakOnId() {
        // Same ENV, same cost, same priority
        // RETRY vs WHATSAPP strings: W > R
        EconomicEstimate e1 = createEstimate(Action.RETRY, "10.00", "1.00", 1);
        EconomicEstimate e2 = createEstimate(Action.WHATSAPP, "10.00", "1.00", 1);
        
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity("opp-1", List.of(e1, e2));
        
        assertThat(decision.selectedAction()).isEqualTo(Action.WHATSAPP);
    }
    
    @Test
    void shouldProduceFailureSafeNoActionWhenEmpty() {
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity("opp-1", List.of());
        
        assertThat(decision.selectedAction()).isEqualTo(Action.NO_ACTION);
        assertThat(decision.noActionOrigin()).contains(NoActionOrigin.FAILURE_SAFE);
    }

    private EconomicEstimate createEstimate(Action action, String env, String cost, int priority) {
        ActionConfiguration config = new ActionConfiguration(action, new BigDecimal(cost), priority, false, null);
        return new EconomicEstimate("opp-1", config, new BigDecimal(env).add(new BigDecimal(cost)), new BigDecimal(cost), new BigDecimal(env));
    }
}
