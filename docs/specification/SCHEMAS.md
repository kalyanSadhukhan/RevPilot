# RevPilot — Canonical Interface Contracts

Version: 1.1

This document defines the canonical data contracts (schemas) exchanged between the primary architectural components of RevPilot.

---

## 1. Core Schemas

### 1.1 Opportunity
- `opportunity_id` (string, required, source: Intake) - Unique identifier for the recovery instance.
- `customer_id` (string, required, source: Intake) - Identifier for the customer, used for frequency constraints.
- `eligible_revenue` (numeric, required, source: Intake) - The authoritative maximum recoverable value.
- `timestamp` (datetime, required, source: Intake) - When the opportunity was ingested.

### 1.2 OpportunityBatch
- `batch_id` (string, required, source: Pipeline Orchestrator)
- `opportunities` (list of Opportunity, required)

### 1.3 EligibilityResult
- `opportunity_id` (string, required, source: Intake)
- `candidate_actions` (list of string, required, source: Eligibility Engine) - Actions passing basic rules.

### 1.4 FeatureContext
- `opportunity_id` (string, required)
- `features` (map of string to numeric/string, required, source: Feature Pipeline) - Cleaned, model-ready covariates.

### 1.5 UpliftEstimate
- `opportunity_id` (string, required)
- `action_id` (string, required)
- `baseline_prob` (numeric, required, source: Counterfactual Engine)
- `treatment_prob` (numeric, required, source: Counterfactual Engine)
- `uplift` (numeric, required, source: Counterfactual Engine)
- `uplift_lower` (numeric, optional, source: Counterfactual Engine) - Uncertainty is unavailable if absent (TBD blocker).
- `uplift_upper` (numeric, optional, source: Counterfactual Engine) - Uncertainty is unavailable if absent (TBD blocker).

### 1.6 EconomicEstimate
- `opportunity_id` (string, required)
- `action_id` (string, required)
- `expected_incremental_revenue` (numeric, required, source: Economic Valuation) - Derived as `uplift * eligible_revenue`.
- `expected_action_cost` (numeric, required, source: Economic Valuation)
- `expected_net_value` (numeric, required, source: Economic Valuation)

### 1.7 OptimizationCandidate
- `opportunity_id` (string, required)
- `action_id` (string, required)
- `expected_incremental_revenue` (numeric, required)
- `expected_action_cost` (numeric, required)
- `expected_net_value` (numeric, required)
- `uplift_lower` (numeric, optional) - Uncertainty is unavailable if absent (TBD blocker).
- `uplift_upper` (numeric, optional) - Uncertainty is unavailable if absent (TBD blocker).
- `eligibility_status` (boolean, required)

### 1.8 OptimizationDecision
- `opportunity_id` (string, required)
- `selected_action_id` (string, required, source: Optimizer)

### 1.9 GuardrailDecision
- `opportunity_id` (string, required)
- `validated_action_id` (string, required, source: Guardrail Engine) - Will be `NO_ACTION` if rejected.

### 1.10 ExecutionCommand
- `opportunity_id` (string, required)
- `action_id` (string, required)
- `execution_payload` (dict, optional, source: Execution Layer)

### 1.11 ExecutionResult
- `opportunity_id` (string, required)
- `action_executed` (string, required)
- `status` (string: SUCCESS | FAILURE, required, source: Execution Layer)
- `execution_timestamp` (datetime, required)

### 1.12 OutcomeRecord
- `opportunity_id` (string, required)
- `action_executed` (string, required)
- `final_revenue_recovered` (numeric, required, source: Outcome Engine)
- `actual_cost` (numeric, required, source: Outcome Engine)

### 1.13 InterventionRecord
- `customer_id` (string, required)
- `opportunity_id` (string, required)
- `action_executed` (string, required)
- `timestamp` (datetime, required)
- `final_revenue_recovered` (numeric, required)
Persisted: YES.

---

## 2. Explicit Component Mapping

1. **Opportunity Intake** emits `OpportunityBatch`.
2. **OpportunityBatch** → **Eligibility Engine** emits `[EligibilityResult]`.
3. `[EligibilityResult]` + `OpportunityBatch` → **Feature / Context** emits `[FeatureContext]`.
4. `[FeatureContext]` + `[EligibilityResult]` → **Counterfactual Engine** emits `[UpliftEstimate]`.
5. `[UpliftEstimate]` + `OpportunityBatch` (for `eligible_revenue`) → **Economic Valuation** emits `[EconomicEstimate]`.
6. `[EconomicEstimate]` + `[UpliftEstimate]` → **Policy Optimizer** receives `[OptimizationCandidate]`, emits `[OptimizationDecision]`.
7. `[OptimizationDecision]` → **Guardrail Engine** emits `[GuardrailDecision]`.
8. `[GuardrailDecision]` → **Execution** emits `[ExecutionResult]`.
9. `[ExecutionResult]` → **Outcome Engine** emits `[OutcomeRecord]`.
10. `[OutcomeRecord]` + `Opportunity` (for `customer_id`) → **History Store** persists `InterventionRecord`.
