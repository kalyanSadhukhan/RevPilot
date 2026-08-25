# RevPilot Specification Audit

## F-001

Severity: CRITICAL

Category: CONTRADICTIONS
Source: ../architecture/ARCHITECTURE.md (Sec 2, 3.5, 3.6), ../specification/PROJECT_SPEC.md (Sec 10)
Problem: `../specification/PROJECT_SPEC.md` requires the Policy Optimizer to maximize aggregate expected net value *subject to* budget and capacity constraints. However, `../architecture/ARCHITECTURE.md` places the Policy Guardrails (which enforce budget and capacity) downstream of the Policy Optimizer.
Why it matters: If guardrails act as a post-optimization filter, they will blindly reject actions after allocation, leading to sub-optimal portfolio allocation and wasted budget. If the optimizer handles constraints internally to maximize value, the separate downstream guardrail enforcement of the same global constraints is either redundant or architecturally conflicting.
Blocking implementation: YES

## F-002

Severity: CRITICAL

Category: IMPLEMENTATION BLOCKERS
Source: ../specification/PROJECT_SPEC.md (Sec 10), ../architecture/ARCHITECTURE.md
Problem: It is unclear whether the system processes a static batch of opportunities (allowing global optimization) or an online stream of real-time events (requiring pacing, shadow prices, or token buckets). The specification requires the optimizer to allocate limited resources subject to a total budget, but does not define the processing model.
Why it matters: The optimization algorithm for a fixed batch is fundamentally different from a real-time streaming allocator. The architecture cannot be implemented without this distinction being defined.
Blocking implementation: YES

## F-003

Severity: CRITICAL

Category: IMPLEMENTATION BLOCKERS
Source: EVALUATION_POLICY.md, DATA_POLICY.md, ASSUMPTIONS.md
Problem: It is unclear how the simulator generates hidden potential outcomes (`Y(control)`, `Y(retry)`, etc.). The system depends entirely on a simulator to provide end-to-end evaluation and synthesize treatment effects, but there is no mathematical definition of the simulator's Data Generating Process (DGP), underlying distributions, or causal mechanisms.
Why it matters: The simulator cannot be built without a defined DGP. The implementation agent is strictly forbidden from inventing financial assumptions, datasets, or system behavior.
Blocking implementation: YES

## F-004

Severity: HIGH

Category: CONTRADICTIONS
Source: AGENTS.md (Sec 5), ../specification/PROJECT_SPEC.md (Sec 9)
Problem: `AGENTS.md` defines Expected Incremental Revenue as `EstimatedTreatmentEffect(i,a) × TransactionValue(i)`. `../specification/PROJECT_SPEC.md` defines it as `EstimatedUplift(i,a) × EligibleRevenue(i)`.
Why it matters: `TransactionValue` and `EligibleRevenue` may represent different financial bases (e.g., if only part of a transaction is recoverable, or taxes are excluded). The exact calculation for uplift valuation is contradictory.
Blocking implementation: YES

## F-005

Severity: HIGH

Category: MISSING INTERFACES
Source: ../specification/PROJECT_SPEC.md (Sec 9), GUARDRAILS.md (Sec 6)
Problem: It is unclear how to compute `ActionCost(i,a)`, `InterventionCost(i,a)`, and `DiscountCost(i,a)`. These variables are used in core equations, but the formulas to calculate them are missing. `GUARDRAILS.md` mentions an "explicit cost calculation" for discounts, but none is provided.
Why it matters: The optimizer cannot calculate expected net value or optimize policies without knowing how to compute the cost of different actions (e.g., is a discount costed at face value, or probability-weighted expected usage?).
Blocking implementation: YES

## F-006

Severity: HIGH

Category: UNDEFINED TERMS
Source: GUARDRAILS.md (Sec 7), ../specification/PROJECT_SPEC.md (Sec 8)
Problem: The mathematical definition of confidence (e.g., standard error, credible interval, prediction variance) is unclear and undefined. The system outputs "confidence/uncertainty" and enforces "confidence thresholds" to prevent uncertain interventions, but lacks the definition to compute it.
Why it matters: Without a rigorous mathematical definition of uncertainty, the counterfactual engine cannot compute it, and the guardrail cannot safely enforce it.
Blocking implementation: YES

## F-007

Severity: HIGH

Category: GUARDRAIL GAPS
Source: ../architecture/ARCHITECTURE.md, GUARDRAILS.md (Sec 5)
Problem: It is unclear how intervention history is persisted. `GUARDRAILS.md` requires enforcing "Maximum one intervention per opportunity within configured period." However, `../architecture/ARCHITECTURE.md` does not specify any state store, database, or history component to track past interventions across system invocations.
Why it matters: Without a persistence layer or definition for intervention history, temporal guardrails cannot be enforced across multiple events, creating a safety gap.
Blocking implementation: YES

## F-008

Severity: HIGH

Category: EVALUATION RISKS
Source: EVALUATION_POLICY.md (Sec 4)
Problem: The specific rules for the "Rule-based policy" baseline are unclear and undefined. The evaluation policy mandates comparing RevPilot against this baseline, but omits its definition.
Why it matters: The implementation agent would have to invent the rule-based policy, risking the creation of an overly weak "straw man" baseline that artificially inflates RevPilot's reported value, violating evaluation integrity.
Blocking implementation: YES

## F-009

Severity: MEDIUM

Category: EVALUATION RISKS
Source: EVALUATION_POLICY.md (Sec 6), DATA_POLICY.md
Problem: Training may use synthetic data generated by the simulator, and final evaluation uses the same simulator. If the model uses functional forms that perfectly match the simulator's DGP, it will perfectly reverse-engineer the simulator rather than learning generalized causal inference.
Why it matters: This creates a high risk of misleading evaluation results ("simulator leakage"), where the model appears highly performant only because it overfit the synthetic generator's specific rules.
Blocking implementation: NO

## F-010

Severity: MEDIUM

Category: DOCUMENTATION GAPS
Source: ../architecture/ARCHITECTURE.md (Sec 6)
Problem: It is unclear what the schema, format, and delivery mechanism for configuration are. The architecture states that business constraints (budget, capacities, thresholds) should be configuration-driven, but omits the specifics.
Why it matters: The policy guardrails and optimizer need a defined input format for constraints to operate.
Blocking implementation: YES

## F-011

Severity: MEDIUM

Category: UNDEFINED TERMS
Source: GUARDRAILS.md (Sec 2), ../specification/PROJECT_SPEC.md (Sec 10)
Problem: It is unclear what makes an action eligible. Both guardrails and the optimizer reference "eligibility rules" (e.g., "action eligibility"). However, the criteria or data fields that determine whether an action is eligible for a specific opportunity are undefined.
Why it matters: The system cannot enforce eligibility without knowing the rules.
Blocking implementation: YES

## F-012

Severity: LOW

Category: MISSING INTERFACES
Source: ../architecture/ARCHITECTURE.md (Sec 3.8)
Problem: It is unclear how the Outcome Engine interfaces with the Simulator or Execution layer. The Outcome Engine is supposed to record final outcomes, but the data flow and integration details are missing.
Why it matters: It is unclear how the Outcome Engine receives asynchronous or delayed recovery results from the simulator, making the data flow incomplete.
Blocking implementation: NO

# Summary

Critical findings: 3
High findings: 5
Medium findings: 3
Low findings: 1

Implementation blockers: 10
Non-blocking issues: 2

# Overall Assessment

- NOT READY FOR IMPLEMENTATION

The current specification contains fundamental architectural contradictions (particularly between the optimizer and guardrails), lacks critical mathematical definitions (simulator DGP, cost formulas, confidence metrics), and omits essential evaluation baselines. Because the implementation agent is strictly prohibited from inventing assumptions, datasets, or system behaviors to fill these gaps, the system cannot be safely or correctly implemented until the specification is revised.
