# RevPilot — Architecture Specification

Version: 1.1

---

# 1. ARCHITECTURAL PRINCIPLE

Separate:
Prediction, Decision, Execution, Measurement, and Explanation.

These responsibilities must not be collapsed into one AI component.

---

# 2. DATA PLANE SEPARATION

The architecture MUST explicitly separate operations into three distinct planes to prevent contamination, data leakage, and improper operational dependencies.

## A. RESEARCH / METHODOLOGY PLANE
**Purpose:** Offline data exploration, model validation, and methodological benchmarking.
**Contains:**
- Criteo Uplift v2.1 Dataset
- Hillstrom MineThatData Dataset
- Model experimentation and offline analysis
**Rules:**
- Criteo and Hillstrom MUST NOT become runtime dependencies of the production decision path.
- These are methodology datasets only and do NOT represent real payment recovery data.
- No payment-specific meanings may be assigned to anonymized features.
- If trained model artifacts from research are allowed into the Production Counterfactual Engine, the artifact MUST have provenance identifying dataset/version, training methodology, model version, feature/preprocessing version, policy/configuration version, evaluation version, and random seed.

## B. REVPRODUCTION DECISION PLANE
**Purpose:** The core bounded-window optimization pipeline for deciding interventions.
**Contains:**
- Opportunity Intake
- Eligibility Engine
- Feature / Context Preparation
- Counterfactual Estimation (Uplift Engine)
- Economic Valuation
- Constrained Optimization (Policy Optimizer)
- Guardrail Validation (Policy Guardrail Engine)
- Execution
- Intervention History Store
- Outcome Recording

## C. SIMULATION / EVALUATION PLANE
**Purpose:** Evaluating the policy decisions against counterfactual ground truths.
**Contains:**
- Causal Simulator
- Hidden Potential Outcomes ($Y(0), Y(a)$)
- Synthetic Payment-Recovery Opportunities
- Baseline Policies (B0-B4)
- Oracle
- Evaluation Scenarios & Metrics
**Rules:**
- The causal simulator is strictly isolated from the production decision engine and provides synthetic opportunities for evaluation.
- The Oracle must have access to true simulated potential outcomes.
- The Production Counterfactual Engine must NOT have access to hidden potential outcomes.
- Baselines B0-B4 must remain evaluation-only.

---

# 3. HIGH-LEVEL ARCHITECTURE & DECISION FLOW

The MVP uses a batch/bounded-window processing model.

                     OPPORTUNITY BATCH
                            |
                            v
                  +--------------------+
                  | Opportunity Intake |
                  +---------+----------+
                            |
                            v
                  +--------------------+
                  | Eligibility Engine |
                  +---------+----------+
                            |
                            v
                  +--------------------+
                  | Feature / Context  |
                  | Preparation        |
                  +---------+----------+
                            |
                            v
               +--------------------------+
               | Counterfactual /         |
               | Uplift Engine            |
               +------------+-------------+
                            |
                            v
                  +--------------------+
                  | Economic Valuation |
                  +---------+----------+
                            |
                            v
                  [ BOUNDED DECISION WINDOW ]
                            |
                            v
                  +--------------------+
                  | Policy Optimizer   |
                  +---------+----------+
                            |
                            v
                  +--------------------+
                  | Policy Guardrail   |
                  | Engine             |
                  +---------+----------+
                            |
                            v
                  +--------------------+
                  | Execution Layer    |
                  +---------+----------+
                            |
                            v
                  +--------------------+
                  | Outcome Engine     |
                  +---------+----------+
                            |
                            v
                  +--------------------+
                  | Intervention       |
                  | History Store      |
                  +--------------------+

---

# 4. OPTIMIZER / GUARDRAIL BOUNDARY

This boundary is mandatory and strictly unidirectional.

**POLICY OPTIMIZER:**
- Evaluates candidate actions and expected economic value.
- Incorporates expected action cost and uncertainty.
- Allocates actions across the batch.
- Satisfies global budget and capacity constraints.
- Returns `Optimizer-selected NO_ACTION` where appropriate (e.g., expected value <= 0).

**POLICY GUARDRAIL ENGINE:**
- Independently validates the optimizer's proposed actions.
- Checks hard budget/capacity limits, intervention frequency, and eligibility.
- If a proposed action fails a guardrail, it MUST reject it and return `Guardrail-enforced NO_ACTION`.
- **MUST NOT** re-optimize, choose another action, silently substitute an action, modify optimizer allocation, or compensate for optimizer mistakes.

---

# 5. CONFIGURATION

RevPilot uses versioned configuration files to keep policies externalized.
- `config/policy.yaml`: enabled actions, objective, NO_ACTION rules.
- `config/constraints.yaml`: budgets, capacities, maximum interventions, cooldown, uncertainty thresholds.
- `config/simulator.yaml`: DGP parameters, recovery distributions, action costs, seeds.
- `config/evaluation.yaml`: train/validation/evaluation splits, baselines, metrics.

Business and simulation parameters MUST NOT be hardcoded into model logic.

---

# 6. REPRODUCIBILITY

Simulation and evaluation must support deterministic seeds.
Every experiment must record dataset version, simulator version, model version, policy version, configuration version, and random seed.
