# RevPilot — Interface Definitions

This document explicitly defines the contracts between the 13 architectural components in the RevPilot High-Level Decision Flow.

*Note: The exact execution mechanism (Synchronous vs. Asynchronous) is currently treated as an OPEN INTERFACE DETAIL (TBD). It will be decided during implementation unless explicitly dictated by the specification.*

---

## 1. Opportunity Intake → Eligibility Engine
**Request/Input:** Batch of raw opportunity events.
- **Required Fields:** `opportunity_id`, `customer_id`, `eligible_revenue`, `timestamp`.
**Response/Output:** Batch of structured opportunities.
**Failure Behavior:** Invalid opportunities are dropped and logged.
DEFINED SAFETY BEHAVIOR: the already-specified failure-safe behavior remains unchanged.
TBD BLOCKER: retry / skip / halt / recovery semantics remain unspecified.
**Ownership:** Intake owns opportunity IDs.

## 2. Eligibility Engine → Feature / Context Layer
**Request/Input:** Structured opportunities.
**Response/Output:** Opportunities enriched with a candidate action set `A_eligible` based on basic eligibility rules.
**Required Fields:** `opportunity_id`, `candidate_actions`.
**Failure Behavior:** If eligibility cannot be determined, default candidate set is `[Failure-safe NO_ACTION]`.

## 3. Feature / Context Layer → Counterfactual / Uplift Engine
**Request/Input:** Enriched opportunities.
**Response/Output:** Feature vectors $X_i$ ready for model inference.
**Failure Behavior:** If feature extraction fails for $i$, $i$ is excluded from the batch or assigned `Failure-safe NO_ACTION`.
DEFINED SAFETY BEHAVIOR: the already-specified failure-safe behavior remains unchanged.
TBD BLOCKER: retry / skip / halt / recovery semantics remain unspecified.

## 4. Counterfactual / Uplift Engine → Economic Valuation Layer
**Request/Input:** Feature vectors $X_i$ and candidate actions $A_{eligible}$.
**Response/Output:** Estimated probabilities and treatment effects for each candidate action.
- **Required Fields:** `opportunity_id`, list of `{action, baseline_prob, treatment_prob, uplift, uncertainty_bounds}`.
**Failure Behavior:** If estimation fails, uplift is zero.

## 5. Economic Valuation Layer → Policy Optimizer
**Request/Input:** Estimated probabilities and effects.
**Response/Output:** Expected Net Value arrays per opportunity per action.
- **Required Fields:** `opportunity_id`, list of `{action, expected_net_value, expected_cost}`.
**Failure Behavior:** If valuation fails, `expected_net_value = 0` (Defaults to Optimizer-selected NO_ACTION).

## 6. Policy Optimizer → Policy Guardrail Engine
**Request/Input:** The optimized portfolio allocation for the entire Bounded Decision Window.
- **Required Fields:** list of `{opportunity_id, proposed_action, expected_cost}`.
**Response/Output:** Unchanged, explicitly validated allocation.
**Failure Behavior:** If optimizer fails to produce a valid allocation or crashes, the entire batch defaults to `Failure-safe NO_ACTION` (safety default).
DEFINED SAFETY BEHAVIOR: the already-specified failure-safe behavior remains unchanged.
TBD BLOCKER: retry / skip / halt / recovery semantics remain unspecified. 

## 7. Policy Guardrail Engine → Execution Layer
**Request/Input:** Validated allocation list.
- **Required Fields:** list of `{opportunity_id, validated_action}`.
**Response/Output:** Commands to execute the actions.
**Failure Behavior:** If an action violates a guardrail (e.g., frequency cooldown, budget exceeded), the Guardrail Engine explicitly rejects it by changing the action to `Guardrail-enforced NO_ACTION`. IT DOES NOT RE-OPTIMIZE.

## 8. Execution Layer → Outcome Engine
**Request/Input:** Execution results.
- **Required Fields:** `opportunity_id`, `action_executed`, `timestamp`.
**Response/Output:** Emitted outcome tracking record.
**Failure Behavior:** Execution failures are marked as failed execution.
DEFINED SAFETY BEHAVIOR: the already-specified failure-safe behavior remains unchanged.
TBD BLOCKER: retry / skip / halt / recovery semantics remain unspecified.

## 9. Outcome Engine → Intervention History Store
**Request/Input:** Finalized outcome records.
- **Required Fields:** `customer_id`, `opportunity_id`, `action_executed`, `result_revenue`, `timestamp`.
**Response/Output:** Persistence acknowledgment.
**Failure Behavior:** Active interventions are prevented.
DEFINED SAFETY BEHAVIOR: the already-specified failure-safe behavior remains unchanged.
TBD BLOCKER: retry / skip / halt / recovery semantics remain unspecified.

## 10. Simulator → Evaluation Engine
**Request/Input:** Synthetic evaluation dataset with hidden potential outcomes.
- **Required Fields:** $X_i$, $Y_i(0)$, $Y_i(a)$ for all $a$.
**Response/Output:** Baseline policy evaluations, Model evaluations, Oracle maximums.
**Failure Behavior:** Fails the evaluation run.

## 11. Model (Policy) → Evaluation Engine
**Request/Input:** Policy decisions on synthetic Evaluation DGP data.
**Response/Output:** Policy metrics (Incremental Revenue, ROI, Regret).
