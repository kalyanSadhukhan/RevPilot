package com.revpilot.pipeline;

import com.revpilot.action.Action;
import com.revpilot.action.ActionConfiguration;
import com.revpilot.counterfactual.MissingUncertaintyException;
import com.revpilot.counterfactual.UpliftEstimate;
import com.revpilot.counterfactual.UpliftEstimationProvider;
import com.revpilot.economics.EconomicValuationEngine;
import com.revpilot.eligibility.CandidateAction;
import com.revpilot.eligibility.EligibilityEngine;
import com.revpilot.features.FeaturePipeline;
import com.revpilot.guardrails.GuardrailDecision;
import com.revpilot.guardrails.GuardrailEngine;
import com.revpilot.history.InterventionHistory;
import com.revpilot.history.InterventionRecord;
import com.revpilot.intake.Opportunity;
import com.revpilot.intake.OpportunityBatch;
import com.revpilot.optimizer.PolicyOptimizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DecisionPipelineTest {

    private DecisionPipeline pipeline;
    
    private EligibilityEngine eligibilityEngine;
    private FeaturePipeline featurePipeline;
    private UpliftEstimationProvider upliftProvider;
    private EconomicValuationEngine valuationEngine;
    private PolicyOptimizer optimizer;
    private GuardrailEngine guardrailEngine;
    
    @BeforeEach
    void setUp() {
        eligibilityEngine = new EligibilityEngine();
        featurePipeline = new FeaturePipeline();
        valuationEngine = new EconomicValuationEngine();
        optimizer = new PolicyOptimizer();
        
        InterventionHistory history = customerId -> {
            if ("blocked-customer".equals(customerId)) {
                return List.of(
                        new InterventionRecord(customerId, "old-1", Action.RETRY, Instant.now(), BigDecimal.ZERO),
                        new InterventionRecord(customerId, "old-2", Action.WHATSAPP, Instant.now(), BigDecimal.ZERO)
                );
            } else if ("db-fail".equals(customerId)) {
                throw new RuntimeException("DB Connection failed");
            }
            return List.of();
        };
        guardrailEngine = new GuardrailEngine(history);
        
        Map<Action, ActionConfiguration> configs = Map.of(
                Action.RETRY, new ActionConfiguration(Action.RETRY, new BigDecimal("1.00"), 1, false, null),
                Action.WHATSAPP, new ActionConfiguration(Action.WHATSAPP, new BigDecimal("0.50"), 2, false, null),
                Action.DISCOUNT, new ActionConfiguration(Action.DISCOUNT, BigDecimal.ZERO, 3, true, new BigDecimal("10.00")),
                Action.PAYMENT_LINK, new ActionConfiguration(Action.PAYMENT_LINK, new BigDecimal("2.00"), 1, false, null),
                Action.NO_ACTION, new ActionConfiguration(Action.NO_ACTION, BigDecimal.ZERO, 99, false, null)
        );
        
        upliftProvider = context -> {
            Action a = context.candidateAction().actionId();
            if (context.opportunity().customerId().equals("missing-uplift")) {
                return Optional.empty();
            }
            if (context.opportunity().customerId().equals("missing-uncertainty")) {
                return Optional.of(new UpliftEstimate(new BigDecimal("0.10"), null, null, new BigDecimal("0.5")));
            }
            if (a == Action.RETRY) {
                return Optional.of(new UpliftEstimate(new BigDecimal("0.20"), new BigDecimal("0.1"), new BigDecimal("0.3"), new BigDecimal("0.5")));
            }
            return Optional.of(new UpliftEstimate(new BigDecimal("-0.10"), new BigDecimal("-0.2"), new BigDecimal("0.0"), new BigDecimal("0.5"))); // Negative for others
        };

        pipeline = new DecisionPipeline(eligibilityEngine, featurePipeline, upliftProvider, valuationEngine, optimizer, guardrailEngine, configs);
    }

    @Test
    void shouldProcessSuccessfulVerticalSlice() {
        Opportunity opp = new Opportunity("opp-1", "cust-1", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        OpportunityBatch batch = new OpportunityBatch("batch-1", List.of(opp), Instant.now(), Instant.now());
        
        List<PipelineResult> results = pipeline.processBatch(batch);
        
        assertThat(results).hasSize(1);
        PipelineResult result = results.get(0);
        
        assertThat(result.opportunityId()).isEqualTo("opp-1");
        assertThat(result.isItemLevelTbd()).isFalse();
        
        GuardrailDecision decision = result.decision().get();
        assertThat(decision.validatedAction()).isEqualTo(Action.RETRY); // EIR = 20, Cost = 1, ENV = 19
        assertThat(decision.noActionOrigin()).isEmpty();
    }
    
    @Test
    void shouldHaltItemOnMissingUncertaintyButContinueBatch() {
        Opportunity opp1 = new Opportunity("opp-1", "missing-uncertainty", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        Opportunity opp2 = new Opportunity("opp-2", "cust-2", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        
        OpportunityBatch batch = new OpportunityBatch("batch-2", List.of(opp1, opp2), Instant.now(), Instant.now());
        
        List<PipelineResult> results = pipeline.processBatch(batch);
        
        assertThat(results).hasSize(2);
        
        // Opp 1 is explicitly blocked as TBD
        PipelineResult res1 = results.get(0);
        assertThat(res1.opportunityId()).isEqualTo("opp-1");
        assertThat(res1.isItemLevelTbd()).isTrue();
        assertThat(res1.tbdReason()).contains("Missing uncertainty interval");
        assertThat(res1.decision()).isEmpty();
        
        // Opp 2 processes successfully
        PipelineResult res2 = results.get(1);
        assertThat(res2.opportunityId()).isEqualTo("opp-2");
        assertThat(res2.isItemLevelTbd()).isFalse();
        assertThat(res2.decision().get().validatedAction()).isEqualTo(Action.RETRY);
    }
    
    @Test
    void shouldProduceFailureSafeNoActionOnMissingUplift() {
        Opportunity opp = new Opportunity("opp-3", "missing-uplift", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        OpportunityBatch batch = new OpportunityBatch("batch-3", List.of(opp), Instant.now(), Instant.now());
        
        List<PipelineResult> results = pipeline.processBatch(batch);
        
        assertThat(results).hasSize(1);
        GuardrailDecision decision = results.get(0).decision().get();
        assertThat(decision.validatedAction()).isEqualTo(Action.NO_ACTION);
        assertThat(decision.noActionOrigin()).contains(NoActionOrigin.FAILURE_SAFE);
    }
    
    @Test
    void shouldProduceGuardrailEnforcedNoActionOnRejection() {
        Opportunity opp = new Opportunity("opp-4", "blocked-customer", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        OpportunityBatch batch = new OpportunityBatch("batch-4", List.of(opp), Instant.now(), Instant.now());
        
        List<PipelineResult> results = pipeline.processBatch(batch);
        
        assertThat(results).hasSize(1);
        GuardrailDecision decision = results.get(0).decision().get();
        assertThat(decision.validatedAction()).isEqualTo(Action.NO_ACTION);
        assertThat(decision.noActionOrigin()).contains(NoActionOrigin.GUARDRAIL_ENFORCED);
    }

    @Test
    void shouldHaltBatchOnComponentCrash() {
        Opportunity opp = new Opportunity("opp-5", "db-fail", Instant.now(), new BigDecimal("100.00"), Collections.emptyMap());
        OpportunityBatch batch = new OpportunityBatch("batch-5", List.of(opp), Instant.now(), Instant.now());
        
        assertThatThrownBy(() -> pipeline.processBatch(batch))
                .isInstanceOf(TbdRecoveryBlockerException.class)
                .hasMessageContaining("Batch halted due to component crash");
    }
}
