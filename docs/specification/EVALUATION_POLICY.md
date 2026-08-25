# RevPilot — Evaluation Policy

Version: 1.1

---

# 1. PURPOSE

The evaluation framework determines whether RevPilot creates economic value
through better intervention allocation.

The goal is not to maximize model accuracy.

The goal is to maximize incremental net revenue while respecting constraints.

---

# 2. PRIMARY METRIC

Incremental Net Revenue.

Definition:

Revenue generated because of the intervention
minus
intervention and discount costs.

---

# 3. SECONDARY METRICS

## Policy uplift

Percentage improvement versus baseline policy.

## ROI

Incremental net revenue / intervention cost.

## Policy regret

Difference between oracle policy value and model policy value.

## Intervention efficiency

Incremental revenue per intervention.

## Budget utilization

Used budget / allowed budget.

## Unnecessary intervention rate

Interventions with estimated/observed non-positive incremental value.

## Calibration

Agreement between predicted and observed probabilities.

## Treatment-effect error

Difference between estimated and known simulated treatment effect where
ground truth is available.

---

# 4. REQUIRED BASELINES

Every final evaluation must compare:

- **B0 (No Intervention)**: Always choose Optimizer-selected NO_ACTION.
- **B1 (Always Retry)**: Choose RETRY if eligible, otherwise NO_ACTION.
- **B2 (Fixed Priority Rule)**: Rank by EligibleRevenue, baseline recovery risk, and intervention cost.
- **B3 (Action-Specific Rule Policy)**: Fixed deterministic rules mapping observable conditions to an intervention.
- **B4 (RevPilot)**: Learned uplift estimates and constrained economic optimizer.
- **Oracle**: Access to true simulated potential outcomes (upper bound, not deployable).

---

# 5. ORACLE

The oracle has access to hidden potential outcomes only for evaluation.

The oracle MUST NOT be available to the model.

The oracle exists only to measure the maximum achievable value within the
simulated environment.

---

# 6. TRAINING

Training may use:

- public uplift datasets
- training split of synthetic data

Training must never use final evaluation outcomes.

---

# 7. VALIDATION

Validation is used for:

- hyperparameter selection
- model comparison
- threshold selection
- policy configuration

---

# 8. FINAL TEST

Final test data must remain frozen.

No model tuning may occur after inspecting final test performance.

---

# 9. SIMULATOR FREEZE

Before final evaluation:

1. freeze simulator version
2. freeze simulator parameters
3. freeze test seed(s)
4. generate final test environment
5. prevent further tuning against test outcomes

---

# 10. FAIR COMPARISON

Every policy must operate on the same:

- opportunities
- budget
- action constraints
- customer population
- transaction values
- simulator environment

---

# 11. REPRODUCIBILITY

Every evaluation must record:

- code version
- dataset version
- simulator version
- model version
- policy version
- random seed
- configuration

Running the same experiment with the same versions and seed should produce
the same results within documented numerical tolerance.

---

# 12. NO HARDCODED RESULTS

Metrics must be generated from actual evaluation output.

Never manually insert performance numbers.

---

# 13. NO METRIC CHERRY-PICKING

Do not report only the best experiment.

Final reporting should include:

- selected configuration
- baseline comparisons
- sensitivity analysis
- limitations
- failure cases

---

# 14. ABLATION TESTS

Where practical, evaluate:

- without uplift estimation
- without cost optimization
- without Uncertainty (UpliftUpper - UpliftLower) guardrail
- without budget constraints
- without customer segmentation

This demonstrates which components actually matter.

---

# 15. SENSITIVITY ANALYSIS

Evaluate changes in:

- recovery budget
- intervention capacity
- discount cost
- communication cost
- treatment-effect strength
- customer mix
- payment-method distribution

---

# 16. DISTRIBUTION SHIFT

At least one experiment should test whether policy performance changes when the evaluation population differs from training data.

The evaluation suite MUST include at minimum:
- **Evaluation A (Standard Shift)**: Moderate change in feature distribution.
- **Evaluation B (Treatment Shift)**: Change in treatment-effect magnitude or heterogeneity.
- **Evaluation C (Stress Scenario)**: More difficult recovery conditions and/or tighter resource constraints.

Results MUST report performance separately for each scenario.

---

# 17. FAILURE ANALYSIS

Document examples where:

- RevPilot selected a worse action
- treatment effect was misestimated
- Uncertainty bound evaluation was too tight/high
- budget was poorly allocated
- simulator assumptions failed

Do not hide failures.

---

# 18. CLAIM POLICY

Claims must match evidence.

Allowed:

"RevPilot improved simulated incremental net revenue by X% over the
best baseline under evaluation environment vX."

Not allowed:

"RevPilot increases merchant revenue by X%."

unless supported by appropriate real-world evidence.

---

# 19. FINAL REPORT

The final evaluation report must include:

- dataset description
- methodology
- baseline definitions
- simulator definition
- model definition
- optimization definition
- metrics
- results
- uncertainty evaluation
- limitations
- reproducibility information
