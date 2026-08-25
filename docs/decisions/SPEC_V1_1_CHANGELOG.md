# RevPilot Specification v1.1 Changelog

This document records the exact changes made to upgrade the RevPilot specification to version 1.1, resolving findings F-001 through F-011.

## 1. ../specification/PROJECT_SPEC.md
- **Updated version** to 1.1.
- **Section 9**: Switched the authoritative baseline for Expected Incremental Revenue from `TransactionValue(i)` to `EligibleRevenue(i)`.
- **Section 9**: Added explicit variables and definitions for `ExpectedActionCost`, `UncertaintyWidth` (interval width), and `ConservativeUplift`.
- **Section 10**: Explicitly introduced the "Bounded Decision Window" (batch processing model) and stated the optimizer solves global constraints over this batch.
- **Section 10**: Added the requirement for an Eligibility Engine to evaluate action eligibility prior to optimization.

## 2. ../architecture/ARCHITECTURE.md
- **Updated version** to 1.1.
- **Section 2**: Updated the High-Level Architecture diagram to include the Eligibility Engine (upstream of counterfactuals) and the Outcome Engine, and marked the Policy Optimizer with "Bounded Window".
- **Section 3.2**: Added the new Eligibility Engine component.
- **Section 3.6**: Updated Policy Optimizer to explicitly mention its operation over a finite batch and its responsibility for global constraints.
- **Section 3.7**: Updated Policy Guardrail Engine to restrict its responsibility strictly to validation and rejection, with no re-optimization allowed.
- **Section 3.8**: Added a new Intervention History Store for persistent relational storage.
- **Section 6**: Expanded the Configuration section with explicit YAML files (`policy.yaml`, `constraints.yaml`, `simulator.yaml`, `evaluation.yaml`).

## 3. DATA_POLICY.md
- **Updated version** to 1.1.
- **Section 7**: Defined the simulator's causal Data Generating Process (DGP) using potential outcomes `Y_i(0)` and `Y_i(a)`, latent baseline propensity `p_base(i)`, and heterogeneous treatment effects `tau(i,a)`.
- **Section 8**: Imposed the requirement for distinct DGP configurations across training, validation, evaluation, and stress testing to prevent simulator leakage.

## 4. GUARDRAILS.md
- **Updated version** to 1.1.
- **Section 4**: Clarified that guardrails independently validate hard budget constraints and reject violating actions (NO_ACTION) but do not re-optimize.
- **Section 5**: Formally required a persistent relational intervention history store to enforce cooldown periods.
- **Section 6**: Provided the explicit formula for calculating discount costs: `DiscountCost = D × P(success under action)`.
- **Section 7**: Defined uncertainty as the width of the confidence interval (`UpliftUpper - UpliftLower`) and tied it to the guardrail threshold.
- **Section 19 (New)**: Appended "Action Eligibility", establishing rules (for Retry, WhatsApp, Discount) evaluated before the optimizer.

## 5. EVALUATION_POLICY.md
- **Updated version** to 1.1.
- **Section 4**: Fully defined the required baselines: B0 (No Intervention), B1 (Always Retry), B2 (Fixed Priority Rule), B3 (Action-Specific Rule Policy), B4 (RevPilot), and the Oracle.
- **Section 16**: Expanded the Distribution Shift mandate to require Evaluation A (Standard Shift), Evaluation B (Treatment Shift), and Evaluation C (Stress Scenario).

## 6. ASSUMPTIONS.md
- **Updated version** to 1.1.
- **Section 8**: Elaborated on the Simulator assumption, explicitly stating it assumes a causal DGP generating hidden potential outcomes that remain inaccessible to the model.

## 7. DECISIONS.md
- **Updated version** to 1.1.
- **DEC-014**: Added decision formally separating the Optimizer (allocation) from Policy Guardrails (safety boundary).
- **DEC-015**: Added decision confirming the Bounded Decision Window (batch) architecture for the MVP.
- **DEC-016**: Added decision designating `EligibleRevenue(i)` as the authoritative economic variable.
- **DEC-017**: Added decision mandating multiple causal DGPs to prevent simulator leakage.
- **DEC-018**: Added decision mandating versioned YAML configuration files.

## 8. DEFINITION_OF_DONE.md
- **Updated version** to 1.1.
- **Optimizer section**: Added checklist items for bounded decision window and global budget/capacity processing.
- **Guardrails section (New)**: Added checklist items for eligibility, history persistence, and uncertainty validation.
- **Simulator section**: Added items for causal DGP and separated training/evaluation DGPs.
- **Evaluation section**: Added items for baselines B0-B4 and distribution shift scenarios.
- **Configuration section (New)**: Added items for the specific YAML configuration files.
