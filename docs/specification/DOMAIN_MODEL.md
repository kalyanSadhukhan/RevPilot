# RevPilot — Canonical Domain Model

Version: 1.1

This document defines the canonical domain concepts used throughout RevPilot. It strictly distinguishes observed data, estimated model outputs, derived economic values, simulation-only ground truth, and production state.

---

## 1. Opportunity
- **Purpose:** Represents a single point in time where a failed or at-risk payment could be subject to a recovery intervention.
- **Required Fields:** `opportunity_id`, `customer_id`, `timestamp`, `eligible_revenue`.
- **Optional Fields:** `raw_features` (dict).
- **Field Meaning:** `eligible_revenue` is the authoritative maximum recoverable monetary value if the intervention succeeds.
- **Ownership:** Owned by Opportunity Intake.
- **Lifecycle:** Created at intake, enriched with features, processed, and preserved in history.
- **State:** Observed/Production state.

## 2. OpportunityBatch (DecisionWindow)
- **Purpose:** A finite collection of opportunities gathered over a defined time interval to be optimized jointly.
- **Required Fields:** `batch_id`, `opportunities` (list of Opportunity), `window_start`, `window_end`.
- **Optional Fields:** None.
- **Ownership:** Owned by the Policy Optimizer / Pipeline Orchestrator.
- **Lifecycle:** Assembled from Intake, optimized, and discarded after execution commands are generated.
- **State:** Production state.

## 3. Action
- **Purpose:** A production intervention selected by RevPilot.
- **Required Fields:** `action_id`, `action_type` (e.g., RETRY, DISCOUNT, WHATSAPP, NO_ACTION).
- **Ownership:** Owned by the Policy Configuration (`policy.yaml`).
- **Lifecycle:** Static definition.
- **State:** Configuration state.

## 4. CandidateAction
- **Purpose:** An action that has passed basic business eligibility rules for a specific opportunity.
- **Required Fields:** `opportunity_id`, `action_id`.
- **Ownership:** Owned by the Eligibility Engine.
- **State:** Derived production state.

## 5. EligibleRevenue
- **Purpose:** The authoritative monetary value available for recovery. 
- **Required Fields:** `value` (numeric).
- **Ownership:** Defined at Intake.
- **Lifecycle:** Constant for the duration of the decision window.
- **State:** Observed.

## 6. Treatment
- **Purpose:** A causal/statistical designation indicating which intervention condition was applied (e.g., in causal modeling and simulation). Must not create ambiguity in the production Action domain model.
- **Required Fields:** `treatment_id`.
- **State:** Observed (in history) or Simulated (in evaluation).

## 7. BaselineOutcome
- **Purpose:** The probability or expected value of success if NO_ACTION is taken.
- **Required Fields:** `p_success_baseline`.
- **Ownership:** Counterfactual Engine.
- **State:** Estimated.

## 8. TreatmentOutcome
- **Purpose:** The probability or expected value of success if a specific action is taken.
- **Required Fields:** `p_success_treatment`.
- **Ownership:** Counterfactual Engine.
- **State:** Estimated.

## 9. UpliftEstimate
- **Purpose:** The estimated causal effect of taking a specific action vs NO_ACTION.
- **Required Fields:** `estimated_uplift` (TreatmentOutcome - BaselineOutcome).
- **Ownership:** Counterfactual Engine.
- **State:** Estimated.

## 10. Uncertainty
- **Purpose:** Represents uncertainty around an UpliftEstimate.
- **Representation:** interval `[uplift_lower, uplift_upper]`.
- **Width:** `uplift_upper - uplift_lower`.
- **Required Fields:** `uplift_lower`, `uplift_upper`.
- **Ownership:** Counterfactual Engine.
- **State:** Estimated.
## 11. ExpectedIncrementalRevenue
- **Purpose:** The monetary value generated specifically by the intervention.
- **Calculation:** `ExpectedIncrementalRevenue(i,a) = UpliftEstimate(i,a) * EligibleRevenue(i)`
- **Ownership:** Economic Valuation Layer.
- **State:** Derived economic value.

## 12. ExpectedActionCost
- **Purpose:** The estimated cost incurred by executing the action.
- **Calculation:** For discount actions: `DiscountAmount(i,a) * P(success | X_i, a)`. For non-discounts: Explicitly defined in action config.
- **Required Fields:** `expected_action_cost`.
- **Ownership:** Economic Valuation Layer.
- **State:** Derived economic value.

## 13. ExpectedNetValue
- **Purpose:** The final optimization objective for a candidate action.
- **Calculation:** `ExpectedIncrementalRevenue(i,a) - ExpectedActionCost(i,a)`
- **Ownership:** Economic Valuation Layer.
- **State:** Derived economic value.

## 14. OptimizationDecision
- **Purpose:** The action selected by the Optimizer to maximize aggregate ExpectedNetValue under constraints.
- **Required Fields:** `opportunity_id`, `selected_action_id`.
- **Ownership:** Policy Optimizer.
- **State:** Production state.

## 15. GuardrailDecision
- **Purpose:** The final, safely validated action permitted for execution.
- **Required Fields:** `opportunity_id`, `validated_action_id`. (May be NO_ACTION if rejected).
- **Ownership:** Policy Guardrail Engine.
- **State:** Production state.

## 16. ExecutionResult
- **Purpose:** What happened when the intervention command was attempted (e.g., API success/failure).
- **Required Fields:** `opportunity_id`, `action_executed`, `execution_timestamp`, `status`.
- **Ownership:** Execution Layer.
- **State:** Production state.

## 17. OutcomeRecord
- **Purpose:** What economic/behavioral result was subsequently observed. Arrives after execution.
- **Required Fields:** `opportunity_id`, `action_executed`, `final_revenue_recovered`, `actual_cost`.
- **Ownership:** Outcome Engine.
- **State:** Observed.

## 18. InterventionRecord
- **Purpose:** The persistent history linking the opportunity, execution, and outcome. Authoritative for guardrail cooldown/frequency checks.
- **Required Fields:** `customer_id`, `opportunity_id`, `action_executed`, `timestamp`, `final_revenue_recovered`.
- **Ownership:** Intervention History Store.
- **State:** Production state (authoritative for guardrails).
