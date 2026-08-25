# RevPilot Specification Resolution

## Resolution of Findings F-001 through F-011

Status: AUTHORITATIVE
Version: 1.1
Purpose: Resolve the specification audit findings before implementation.

IMPORTANT:

These resolutions are now part of the RevPilot specification.

Implementation must follow these decisions exactly.

The implementation agent MUST NOT reinterpret, extend, or replace these
decisions without an explicit specification change.

---

# F-001 — Optimizer vs Policy Guardrails

## Finding

The previous architecture placed Policy Guardrails after the Policy
Optimizer while the optimizer was also responsible for satisfying global
budget and capacity constraints.

This created ambiguity regarding whether guardrails were responsible for
optimization or merely validation.

## Resolution

The Policy Optimizer is responsible for producing the optimal allocation
subject to all GLOBAL allocation constraints.

Policy Guardrails are responsible for:

1. validating action-level eligibility;
2. validating hard safety constraints;
3. validating the optimizer's output;
4. rejecting invalid decisions;
5. preventing execution when a hard constraint is violated.

Policy Guardrails MUST NOT re-optimize or substitute actions after the
optimizer has produced its allocation.

## Authoritative flow

Candidate opportunities
↓
Action eligibility
↓
Counterfactual estimation
↓
Economic valuation
↓
Policy Optimizer
↓
Optimized allocation satisfying global constraints
↓
Policy Guardrails
↓
Execution
↓
Outcome measurement

## Global constraints

The optimizer MUST account for:

- total intervention budget;
- per-action capacity;
- any configured portfolio-level limits.

## Guardrail responsibility

Guardrails MUST independently validate:

- action eligibility;
- intervention frequency;
- opportunity state;
- action-specific hard limits;
- uncertainty threshold;
- budget/capacity consistency;
- required execution conditions.

If an optimized action fails a hard guardrail, the action MUST be rejected.

The guardrail layer MUST NOT silently replace it with another action.

The rejected action is recorded in the audit trail.

## Principle

Optimizer = choose the best feasible portfolio.

Guardrails = verify that the proposed portfolio is safe and executable.

Guardrails are therefore a safety boundary, not a second optimizer.

---

# F-002 — Batch vs Streaming Processing Model

## Finding

The previous specification did not define whether RevPilot operated as a
batch optimizer or a real-time streaming allocator.

## Resolution

The RevPilot MVP operates on a BOUNDED DECISION WINDOW.

A decision window is a finite batch of recovery opportunities available for
joint optimization.

Example:

    Decision Window
          ↓
    10,000 opportunities
          ↓
    Estimate action values
          ↓
    Apply constraints
          ↓
    Optimize portfolio
          ↓
    Produce decisions

The MVP does NOT implement a continuously running distributed streaming
allocator.

## Decision-window definition

Each optimization invocation receives:

- a finite set of opportunities;
- a configuration snapshot;
- a finite intervention budget;
- action capacities;
- the current intervention history.

The optimizer returns decisions for that batch only.

## Why this model is authoritative

The core research/product problem is portfolio-level allocation of scarce
recovery resources.

A bounded decision window allows RevPilot to demonstrate:

- joint optimization;
- opportunity prioritization;
- budget allocation;
- action allocation;
- NO_ACTION decisions;
- measurable incremental value.

## Future extension

A future implementation MAY transform the bounded optimizer into a rolling
window or streaming allocator.

That is explicitly OUT OF SCOPE for the MVP.

No Kafka, distributed event processing, token-bucket infrastructure, or
real-time global pacing system is required for the MVP.

---

# F-003 — Simulator Data Generating Process

## Finding

The simulator lacked a mathematical definition for generating hidden
potential outcomes.

## Resolution

RevPilot uses a causal simulation framework based on potential outcomes.

For every opportunity i and eligible action a, the simulator defines:

    Y_i(0)

    Y_i(a)

where:

- Y_i(0) = outcome if no intervention occurs;
- Y_i(a) = outcome if action a occurs.

The simulator MUST generate all potential outcomes internally before the
policy decision is made.

Only the outcome corresponding to the selected action is exposed as the
observed outcome during simulated execution.

## Opportunity features

Each opportunity MAY contain:

- customer behaviour features;
- payment history;
- payment method;
- failure reason;
- transaction amount;
- merchant context;
- retry count;
- time since failure;
- historical recovery rate;
- customer segment;
- action eligibility attributes.

The exact feature set is defined in the data schema.

## Latent recovery propensity

The simulator generates a latent baseline recovery propensity:

    p_base(i)

This represents the probability that the opportunity would recover without
an intervention.

The baseline propensity is a function of opportunity features and latent
noise.

## Treatment effects

Each action produces a treatment effect:

    tau(i,a)

The treatment effect is allowed to vary across opportunities.

Therefore:

    P(Y_i(a)=1)
        =
    clip(p_base(i) + tau(i,a), 0, 1)

where clip restricts the resulting probability to [0,1].

## Heterogeneous treatment effects

Treatment effects MUST NOT be constant across all opportunities.

The simulator SHOULD permit treatment effects to depend on relevant
features such as:

- payment method;
- failure type;
- customer history;
- transaction value;
- time since failure;
- prior retry attempts.

This creates heterogeneous treatment response.

## Multiple DGPs

The simulator MUST support separate DGP configurations for:

1. training;
2. validation;
3. evaluation;
4. stress testing.

The evaluation DGP MUST NOT be an exact copy of the training DGP.

At minimum, evaluation must include distributional variation in one or more
of:

- feature distributions;
- treatment-effect strength;
- treatment-effect heterogeneity;
- action costs;
- recovery propensity;
- feature-treatment interactions.

## Simulator leakage prevention

The model MUST NOT receive:

- latent treatment effects;
- hidden potential outcomes;
- simulator-only variables;
- future outcomes.

The model may only use features that would be available at decision time.

## Evaluation principle

The simulator exists to provide controlled counterfactual ground truth.

Performance MUST be evaluated on held-out opportunities generated under a
DGP that differs sufficiently from the training generator to test
generalization.

---

# F-004 — TransactionValue vs EligibleRevenue

## Finding

The specification used both TransactionValue and EligibleRevenue when
calculating expected incremental revenue.

## Resolution

The authoritative economic variable is:

    EligibleRevenue(i)

Definition:

EligibleRevenue is the monetary amount attributable to the recovery
opportunity that is eligible to be recovered through the modeled action.

Expected Incremental Revenue is defined as:

    EIR(i,a)
      =
    EstimatedUplift(i,a)
    ×
    EligibleRevenue(i)

TransactionValue MAY exist as a raw input field.

However, TransactionValue MUST NOT be used directly in the EIR equation
unless it is explicitly equal to EligibleRevenue for the given opportunity.

## Example

Transaction value = ₹2,000

Eligible recoverable amount = ₹1,500

Then:

    EligibleRevenue = ₹1,500

If estimated incremental recovery probability is 0.10:

    EIR = 0.10 × ₹1,500
        = ₹150

The optimizer therefore values the opportunity at ₹150 incremental
revenue before intervention costs.

---

# F-005 — Action Cost

## Finding

ActionCost, InterventionCost and DiscountCost were referenced without
authoritative calculation rules.

## Resolution

The authoritative variable is:

    ActionCost(i,a)

It represents the expected monetary cost attributable to selecting action
a for opportunity i.

The general economic equation is:

    ExpectedNetValue(i,a)
      =
    ExpectedIncrementalRevenue(i,a)
    -
    ExpectedActionCost(i,a)

## Action cost categories

### Retry

Retry cost includes the incremental processing/infrastructure cost
associated with the retry.

The simulator configuration provides the assumed retry cost.

### WhatsApp / messaging

Messaging cost is represented as a configurable per-message cost.

### Payment Link

Payment-link recovery cost consists of any configured messaging and
payment-related incremental costs.

### Discount

Discount cost is outcome-dependent.

For a discount with amount D:

    DiscountCost
      =
    D × P(success under action)

when the discount is only incurred upon successful recovery.

If the simulator defines a different commercial mechanism, the configured
cost function MUST explicitly state it.

## No hidden costs

The implementation MUST NOT invent additional financial costs.

Every modeled cost must originate from:

- explicit configuration;
- simulator configuration;
- documented deterministic calculation.

## Net value

The optimizer MUST use:

    ENV(i,a)
      =
    EIR(i,a)
    -
    ExpectedActionCost(i,a)

where ENV means Expected Net Value.

---

# F-006 — Confidence / Uncertainty

## Finding

The previous specification referenced confidence thresholds without
defining uncertainty.

## Resolution

RevPilot uses uncertainty around the estimated incremental treatment effect
as its decision uncertainty measure.

The primary model output is:

    EstimatedUplift(i,a)

along with:

    UpliftLower(i,a)
    UpliftUpper(i,a)

representing the configured uncertainty interval.

The width of this interval is the authoritative uncertainty measure:

    UncertaintyWidth(i,a)
      =
    UpliftUpper(i,a)
    -
    UpliftLower(i,a)

## Conservative value

For guardrail purposes, RevPilot MAY use a conservative incremental value:

    ConservativeUplift(i,a)
      =
    UpliftLower(i,a)

The conservative expected incremental revenue is:

    ConservativeEIR(i,a)
      =
    ConservativeUplift(i,a)
    ×
    EligibleRevenue(i)

## Uncertainty guardrail

If uncertainty exceeds the configured maximum threshold, the action is
considered insufficiently reliable for autonomous execution.

The resulting decision is:

    NO_ACTION

unless an explicitly configured non-autonomous action is supported.

## Important restriction

The implementation MUST NOT present confidence as a generic LLM confidence
score.

Confidence must be derived from the quantitative prediction system.

---

# F-007 — Intervention History Persistence

## Finding

The guardrails required intervention-history checks, but the architecture
did not define persistence.

## Resolution

RevPilot uses persistent decision/outcome storage.

The MVP persistence layer is relational storage.

The system MUST persist, at minimum:

- opportunity_id;
- decision_id;
- selected_action;
- decision_timestamp;
- execution_status;
- outcome status;
- configuration/policy version.

## Intervention-frequency rule

For every opportunity, the guardrail layer MUST be able to determine
whether an intervention has already been attempted within the configured
cooldown period.

If:

    previous_intervention = TRUE

and the configured policy prohibits another intervention,

the opportunity MUST receive:

    NO_ACTION

## State authority

The persistent intervention history is authoritative for guardrail
validation.

The optimizer MUST NOT assume that the opportunity has never been
previously contacted.

## Auditability

Every blocked decision resulting from intervention history MUST be
recorded with a reason code.

Example:

    BLOCKED_PREVIOUS_INTERVENTION

---

# F-008 — Rule-Based Baseline

## Finding

The evaluation policy required a rule-based baseline without defining it.

## Resolution

The evaluation suite MUST include the following baselines.

### B0 — No Intervention

Always choose:

    NO_ACTION

This establishes the natural recovery baseline.

### B1 — Always Retry

For every eligible opportunity where retry is available:

    RETRY

Otherwise:

    NO_ACTION

### B2 — Fixed Priority Rule

Rank eligible opportunities using a deterministic business rule based on
observable decision-time features.

The rule MUST NOT use future outcomes.

The default priority ordering is:

1. higher EligibleRevenue;
2. higher historical baseline recovery risk;
3. lower intervention cost.

Ties are resolved deterministically.

### B3 — Action-Specific Rule Policy

Use deterministic rules mapping observable opportunity conditions to a
specific intervention.

The rule set MUST be documented and fixed before final evaluation.

### B4 — RevPilot

Use the learned uplift estimates and constrained economic optimizer.

### Oracle — Evaluation Upper Bound

The simulator MAY provide an oracle policy for analysis.

The oracle has access to true simulated potential outcomes.

The oracle MUST NOT be presented as a deployable system.

Its purpose is to estimate the theoretical performance ceiling under the
simulated environment.

## Baseline integrity

Baseline policies MUST be frozen before final evaluation.

The baseline MUST NOT be intentionally weakened to make RevPilot appear
better.

All policies are evaluated on the same held-out evaluation opportunities.

---

# F-009 — Simulator Leakage

## Finding

Training and evaluation on the same simulator could allow the model to
learn the simulator rather than generalizable treatment effects.

## Resolution

RevPilot separates:

    Training DGP
    Validation DGP
    Evaluation DGP
    Stress DGP

The final evaluation MUST be performed on held-out data generated under an
evaluation configuration that is not identical to the training DGP.

## Required evaluation conditions

At minimum, the evaluation suite must include:

### Evaluation A — Standard Shift

Moderate change in feature distribution.

### Evaluation B — Treatment Shift

Change in treatment-effect magnitude or heterogeneity.

### Evaluation C — Stress Scenario

More difficult recovery conditions and/or tighter resource constraints.

## No simulator variables

Simulator-specific latent variables MUST NOT be exposed to the model.

Examples include:

- true treatment effect;
- hidden recovery propensity;
- hidden potential outcomes;
- simulator random seed;
- oracle value.

## Reporting

Results MUST report performance separately for:

- standard evaluation;
- distribution-shift evaluation;
- stress evaluation.

A single aggregate score is insufficient.

---

# F-010 — Configuration Interface

## Finding

The architecture required configuration-driven business constraints but
did not define the configuration interface.

## Resolution

RevPilot uses versioned configuration files.

Configuration is separated into:

    config/
        policy.yaml
        constraints.yaml
        simulator.yaml
        evaluation.yaml

## constraints.yaml

Contains business constraints such as:

- total intervention budget;
- per-action capacity;
- maximum interventions per opportunity;
- cooldown period;
- uncertainty threshold;
- action eligibility constraints.

## policy.yaml

Contains policy-level configuration such as:

- enabled actions;
- optimization objective;
- NO_ACTION rules;
- policy version.

## simulator.yaml

Contains:

- DGP parameters;
- recovery distributions;
- treatment-effect parameters;
- action costs;
- simulation seed;
- dataset size.

## evaluation.yaml

Contains:

- train/validation/evaluation split configuration;
- evaluation DGP;
- baseline configuration;
- metric configuration;
- random seeds.

## Configuration rules

Business and simulation parameters MUST NOT be hardcoded into model logic.

Every evaluation run MUST record:

- configuration version;
- policy version;
- model version;
- random seed.

This ensures reproducibility.

---

# F-011 — Action Eligibility

## Finding

The specification referenced action eligibility without defining it.

## Resolution

Eligibility is evaluated BEFORE economic optimization.

For every opportunity i and action a:

    Eligible(i,a) ∈ {TRUE, FALSE}

An action is eligible only if all required conditions are satisfied.

## General eligibility conditions

An action must satisfy:

1. opportunity is in a recoverable state;
2. action is technically available;
3. action is commercially permitted;
4. action-specific requirements are satisfied;
5. intervention-frequency constraints are satisfied;
6. required input data exists;
7. action is not explicitly blocked by configuration.

## Example — Retry

Retry is eligible only when:

- payment failure is retryable;
- retry window remains valid;
- retry count is below configured maximum;
- no conflicting intervention has occurred.

## Example — WhatsApp

WhatsApp is eligible only when:

- the customer has an eligible communication channel;
- messaging is permitted;
- required contact information exists;
- cooldown rules are satisfied.

## Example — Discount

Discount is eligible only when:

- the merchant allows the configured offer;
- the opportunity is commercially eligible;
- discount cost can be explicitly calculated;
- the configured discount limit is not exceeded.

## Eligibility ordering

Eligibility MUST be evaluated before the optimizer.

The optimizer MUST NEVER allocate an action to an ineligible opportunity.

## Eligibility result

For every opportunity/action pair, the system records:

    eligible = TRUE/FALSE

and, when false:

    eligibility_reason

Example reason codes:

    NON_RETRYABLE_FAILURE
    RETRY_LIMIT_REACHED
    NO_COMMUNICATION_CHANNEL
    DISCOUNT_NOT_ALLOWED
    PREVIOUS_INTERVENTION
    MISSING_REQUIRED_DATA
    ACTION_DISABLED

## No silent eligibility assumptions

If eligibility cannot be determined from available information, the action
MUST be treated as ineligible.

The implementation MUST NOT assume eligibility.

---

# AUTHORITATIVE DECISION PIPELINE

After resolving F-001 through F-011, the complete MVP decision pipeline is:

    Opportunity Batch
          ↓
    Eligibility Engine
          ↓
    Candidate Action Set
          ↓
    Counterfactual / Uplift Estimation
          ↓
    Economic Valuation
          ↓
    Portfolio Optimizer
          ↓
    Optimized Allocation
          ↓
    Policy Guardrails
          ↓
    Execution Simulator
          ↓
    Outcome Engine
          ↓
    Evaluation Engine
          ↓
    Metrics / Audit Trail

---

# AUTHORITATIVE DECISION OBJECT

Every optimized decision MUST conceptually contain:

    decision_id
    opportunity_id
    selected_action
    expected_incremental_revenue
    expected_action_cost
    expected_net_value
    estimated_uplift
    uplift_lower_bound
    uplift_upper_bound
    eligibility_status
    guardrail_status
    policy_version
    model_version
    configuration_version
    decision_timestamp

If NO_ACTION is selected, the system MUST record a reason.

Examples:

    NEGATIVE_EXPECTED_VALUE
    HIGH_UNCERTAINTY
    BUDGET_EXHAUSTED
    CAPACITY_EXHAUSTED
    INELIGIBLE
    PREVIOUS_INTERVENTION
    NO_POSITIVE_INCREMENTAL_VALUE

---

# AUTHORITATIVE OPTIMIZATION OBJECTIVE

For each eligible opportunity/action pair:

    ExpectedNetValue(i,a)
      =
    EstimatedUplift(i,a)
    ×
    EligibleRevenue(i)
    -
    ExpectedActionCost(i,a)

The optimizer seeks to maximize:

    Σ ExpectedNetValue(i,a)

subject to:

    Σ intervention_cost ≤ total_budget

and:

    action_count(a) ≤ capacity(a)

and:

    at most one selected action per opportunity

and:

    selected actions must be eligible.

NO_ACTION has:

    ExpectedNetValue = 0

Therefore, an intervention should only be selected when its expected
incremental net value is greater than the value of doing nothing, subject
to all constraints.

---

# FINAL PRINCIPLE

RevPilot is NOT primarily a payment retry system.

RevPilot is a constrained incremental-revenue decision engine.

The fundamental decision is:

    "Which action, if any, creates the greatest expected incremental
     net revenue for this opportunity, and how should scarce intervention
     resources be allocated across the entire batch?"

The system must be capable of deciding:

    RETRY
    WHATSAPP
    PAYMENT_LINK
    DISCOUNT
    NO_ACTION

The NO_ACTION decision is a first-class outcome.

No action is selected merely because recovery is possible.

The system optimizes for incremental economic value, not gross recovered
payments.
