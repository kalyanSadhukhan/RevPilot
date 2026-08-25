package com.revpilot.pipeline;

import com.revpilot.action.Action;
import com.revpilot.action.ActionConfiguration;
import com.revpilot.counterfactual.MissingUncertaintyException;
import com.revpilot.counterfactual.UpliftEstimate;
import com.revpilot.counterfactual.UpliftEstimationProvider;
import com.revpilot.economics.EconomicEstimate;
import com.revpilot.economics.EconomicValuationEngine;
import com.revpilot.eligibility.CandidateAction;
import com.revpilot.eligibility.EligibilityEngine;
import com.revpilot.eligibility.EligibilityResult;
import com.revpilot.features.FeatureContext;
import com.revpilot.features.FeaturePipeline;
import com.revpilot.guardrails.GuardrailDecision;
import com.revpilot.guardrails.GuardrailEngine;
import com.revpilot.intake.Opportunity;
import com.revpilot.intake.OpportunityBatch;
import com.revpilot.optimizer.OptimizationDecision;
import com.revpilot.optimizer.PolicyOptimizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Orchestrates the vertical slice decision pipeline.
 * Explicitly distinguishes item-level failure scope (Failure-safe NO_ACTION)
 * from batch-level failure scope (TbdRecoveryBlockerException).
 */
public class DecisionPipeline {

    private final EligibilityEngine eligibilityEngine;
    private final FeaturePipeline featurePipeline;
    private final UpliftEstimationProvider upliftProvider;
    private final EconomicValuationEngine valuationEngine;
    private final PolicyOptimizer optimizer;
    private final GuardrailEngine guardrailEngine;
    private final Map<Action, ActionConfiguration> actionConfigs;

    public DecisionPipeline(
            EligibilityEngine eligibilityEngine,
            FeaturePipeline featurePipeline,
            UpliftEstimationProvider upliftProvider,
            EconomicValuationEngine valuationEngine,
            PolicyOptimizer optimizer,
            GuardrailEngine guardrailEngine,
            Map<Action, ActionConfiguration> actionConfigs) {
        this.eligibilityEngine = eligibilityEngine;
        this.featurePipeline = featurePipeline;
        this.upliftProvider = upliftProvider;
        this.valuationEngine = valuationEngine;
        this.optimizer = optimizer;
        this.guardrailEngine = guardrailEngine;
        this.actionConfigs = actionConfigs;
    }

    public List<PipelineResult> processBatch(OpportunityBatch batch) {
        List<PipelineResult> finalResults = new ArrayList<>();

        for (Opportunity opportunity : batch.opportunities()) {
            try {
                GuardrailDecision decision = processOpportunity(opportunity);
                finalResults.add(PipelineResult.resolved(opportunity.opportunityId(), decision));
            } catch (MissingUncertaintyException ex) {
                // TBD Blocker - explicitly represented as an item-level TBD state.
                // Does NOT halt the batch. Does NOT substitute [0,0]. Does NOT invent a NO_ACTION.
                finalResults.add(PipelineResult.itemLevelTbd(opportunity.opportunityId(), "Missing uncertainty interval"));
            } catch (IllegalArgumentException | IllegalStateException ex) {
                // Item level failure (e.g. missing eligibility context) -> Failure-safe NO_ACTION
                GuardrailDecision fallback = GuardrailDecision.passthroughNoAction(opportunity.opportunityId(), NoActionOrigin.FAILURE_SAFE);
                finalResults.add(PipelineResult.resolved(opportunity.opportunityId(), fallback));
            } catch (Exception ex) {
                // Component crash (e.g. Optimizer NPE, DB down) -> Halt batch with TBD Blocker Exception
                throw new TbdRecoveryBlockerException("Batch halted due to component crash", ex);
            }
        }
        return finalResults;
    }

    private GuardrailDecision processOpportunity(Opportunity opportunity) {
        // 1. Eligibility
        EligibilityResult eligibility = eligibilityEngine.evaluate(opportunity);
        
        // 2. Valuation
        List<EconomicEstimate> estimates = new ArrayList<>();
        for (CandidateAction candidate : eligibility.eligibleActions()) {
            FeatureContext context = featurePipeline.buildContext(opportunity, candidate);
            Optional<UpliftEstimate> upliftOpt = upliftProvider.estimateUplift(context);
            
            if (upliftOpt.isEmpty()) {
                // Missing uplift -> candidate unavailable -> drop from optimization list
                continue;
            }
            
            UpliftEstimate uplift = upliftOpt.get();
            // This triggers MissingUncertaintyException if uncertainty is missing
            uplift.getUncertaintyWidth();
            
            ActionConfiguration config = actionConfigs.get(candidate.actionId());
            if (config == null) throw new IllegalStateException("Missing config for action " + candidate.actionId());
            
            EconomicEstimate estimate = valuationEngine.calculateEconomicValue(opportunity, config, uplift);
            estimates.add(estimate);
        }
        
        // 3. Optimizer
        OptimizationDecision decision = optimizer.optimizeSingleOpportunity(opportunity.opportunityId(), estimates);
        
        // 4. Guardrails
        return guardrailEngine.validate(decision, opportunity);
    }
}
