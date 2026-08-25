# RevPilot — Component Responsibilities

This document defines the 13 required architectural components for RevPilot, mapping to the v1.1 Specification.

---

### 1. Opportunity Intake
- **Responsibility:** Ingest payment/revenue events, identify recovery opportunities, and classify opportunity type. Forms the bounded batch of opportunities.
- **Non-Responsibilities:** Does not determine eligibility or optimal intervention.
- **State Ownership:** Owns raw opportunity data and initial Opportunity IDs.
- **Config Dependencies:** None.

### 2. Eligibility Engine
- **Responsibility:** Determine the candidate action set for each opportunity by evaluating basic business eligibility rules *before* optimization.
- **Non-Responsibilities:** Does not decide which eligible action to take.
- **State Ownership:** Stateless.
- **Config Dependencies:** `config/policy.yaml` (enabled actions).

### 3. Feature / Context Layer
- **Responsibility:** Extract, validate, and preprocess features without leaking future/post-treatment information.
- **Non-Responsibilities:** Does not do causal estimation.
- **State Ownership:** Owns feature scaling/transformation statistics (fit on training data).
- **Config Dependencies:** None.

### 4. Counterfactual / Uplift Engine
- **Responsibility:** Estimate baseline outcome probability, treatment outcome probability, treatment effect (uplift), and Uncertainty (UpliftUpper - UpliftLower).
- **Non-Responsibilities:** Does not convert probabilities into monetary value.
- **State Ownership:** Owns the trained model weights.
- **Config Dependencies:** None.

### 5. Economic Valuation Layer
- **Responsibility:** Convert model probability outputs into expected incremental revenue, expected action cost, and expected net value using the eligible revenue.
- **Non-Responsibilities:** Makes no business policy decisions or portfolio allocations.
- **State Ownership:** Stateless.
- **Config Dependencies:** `config/policy.yaml` (objective formulation).

### 6. Policy Optimizer
- **Responsibility:** Maximize aggregate expected net value over a bounded decision window (batch) subject to global budget and capacity constraints. Selects the optimal action for each opportunity.
- **Non-Responsibilities:** Does NOT execute actions or check hard historical safety guardrails (like cooldown).
- **State Ownership:** Stateless (solves optimization per window).
- **Config Dependencies:** `config/constraints.yaml` (budgets, capacities).

### 7. Policy Guardrail Engine
- **Responsibility:** Independently validate the optimizer's proposed actions against hard safety constraints, frequency limits, and cooldowns. Reject invalid actions by returning `Guardrail-enforced NO_ACTION`.
- **Non-Responsibilities:** MUST NOT re-optimize, substitute, or choose alternative actions if a guardrail fails.
- **State Ownership:** Stateless logic, queries Intervention History Store.
- **Config Dependencies:** `config/constraints.yaml` (maximum interventions, cooldown, uncertainty thresholds, budget guardrails).

### 8. Intervention History Store
- **Responsibility:** Persistent relational storage of past interventions and outcomes. Authoritative source for frequency constraints.
- **Non-Responsibilities:** Does not make decisions.
- **State Ownership:** Owns persistent execution and outcome states.
- **Config Dependencies:** None.

### 9. Execution Layer
- **Responsibility:** Emit commands to simulate (or execute) the final validated actions.
- **Non-Responsibilities:** Does not modify decisions.
- **State Ownership:** Stateless.
- **Config Dependencies:** None.

### 10. Outcome Engine
- **Responsibility:** Record the action taken, observed result, recovered amount, and intervention cost.
- **Non-Responsibilities:** Does not calculate evaluation metrics.
- **State Ownership:** Stateless (passes to History Store).
- **Config Dependencies:** None.

### 11. Simulator
- **Responsibility:** Generate hidden potential outcomes $Y(0), Y(a)$ according to defined Data Generating Processes (DGP) for evaluation.
- **Non-Responsibilities:** MUST be completely isolated from production decision logic. It provides synthetic opportunities, not production features.
- **State Ownership:** Owns DGP parameters and synthetic ground truth.
- **Config Dependencies:** `config/simulator.yaml` (DGP parameters, recovery distributions, action costs, seeds).

### 12. Evaluation Engine
- **Responsibility:** Compare learned policies against baselines (B0-B4) and the Oracle using simulator ground truth. Calculate incremental revenue, ROI, and policy regret.
- **Non-Responsibilities:** Does not feed metrics back into the real-time production optimizer.
- **State Ownership:** Stateless.
- **Config Dependencies:** `config/evaluation.yaml` (splits, baselines, metrics).

### 13. Configuration Layer
- **Responsibility:** Provide versioned, externalized configurations (`policy.yaml`, `constraints.yaml`, `simulator.yaml`, `evaluation.yaml`).
- **Non-Responsibilities:** Does not contain business logic.
- **State Ownership:** Owns system configuration state.
- **Config Dependencies:** N/A.
