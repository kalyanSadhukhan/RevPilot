# RevPilot — Product Specification

Version: 1.1
Status: ACTIVE
Date: 2026-08-24

---

# 1. PRODUCT NAME

RevPilot

Subtitle:

Counterfactual Revenue Recovery Policy Engine

---

# 2. PROBLEM

Merchants lose revenue through:

- failed payments
- abandoned checkout
- subscription renewal failures
- payment-method problems
- temporary payment failures
- customers who require additional recovery intervention

A merchant may have multiple possible recovery actions:

- retry
- payment link
- customer communication
- discount
- no action

The problem is not simply identifying revenue at risk.

The harder problem is:

> Which intervention should be applied to which opportunity, when,
> under what constraints, and does the intervention actually create
> incremental revenue?

---

# 3. PRODUCT THESIS

Existing payment infrastructure can execute payment recovery actions.

RevPilot focuses on the decision layer:

1. identify revenue opportunities
2. estimate baseline recovery probability
3. estimate treatment-specific recovery probability
4. estimate incremental impact
5. convert impact into monetary value
6. account for intervention cost
7. optimize allocation under merchant constraints
8. execute or simulate the selected policy
9. measure actual outcomes
10. maintain an auditable record

---

# 4. CORE DIFFERENTIATION

RevPilot is not positioned as another recovery agent.

The product differentiator is:

Counterfactual revenue intelligence + economic policy optimization.

The central question is:

> "How much additional net revenue will this intervention create
> compared with doing nothing or using another intervention?"

---

# 5. MVP SCOPE

The MVP must support:

## Revenue opportunity types

1. Failed payments
2. Abandoned checkout
3. Subscription renewal failures

---

## Recovery actions

1. NO_ACTION
2. RETRY
3. PAYMENT_LINK
4. WHATSAPP
5. DISCOUNT

---

## Core capabilities

### Opportunity detection

Identify transactions/events that may represent recoverable revenue.

### Baseline estimation

Estimate probability of recovery without intervention.

### Treatment estimation

Estimate probability of recovery under each eligible intervention.

### Uplift estimation

Estimate incremental effect of each intervention.

### Economic valuation

Convert estimated uplift into expected incremental monetary value.

### Policy optimization

Allocate interventions subject to constraints.

### Simulation

Allow merchants to test alternative policies.

### Measurement

Compare the selected policy against baselines.

### Auditability

Record why every decision was made.

### Explanation

Allow the AI analyst to explain decisions from structured outputs.

---

# 6. OUT OF SCOPE

The MVP will NOT implement:

- actual payment processing
- production payment retries
- production WhatsApp delivery
- real discount issuance
- real financial transfers
- fraud detection
- payment routing
- chargeback management
- accounting
- merchant settlement
- KYC
- regulatory reporting
- autonomous financial decisions
- fully autonomous agents

---

# 7. SYSTEM INPUTS

A recovery opportunity should contain, where available:

- opportunity_id
- customer_id
- transaction_id
- transaction amount
- payment method
- failure reason
- transaction timestamp
- customer tenure
- historical transaction count
- historical success rate
- historical failure rate
- historical recovery rate
- average transaction value
- customer value/LTV estimate
- previous intervention count
- previous intervention outcomes
- time since failure
- merchant constraints

---

# 8. SYSTEM OUTPUT

For every opportunity/action pair:

- baseline probability
- treatment probability
- estimated uplift
- expected incremental revenue
- intervention cost
- discount cost
- expected net incremental value
- uncertainty interval
- recommended action
- policy version
- model version

---

# 9. CORE DECISION MODEL

For opportunity i and action a:

# BaselineProbability(i)

P(Y_i(0)=1 | X_i)

# TreatmentProbability(i,a)

P(Y_i(a)=1 | X_i)

# EstimatedUplift(i,a)

TreatmentProbability(i,a) - BaselineProbability(i)

# Uncertainty(i,a) width

UpliftUpper(i,a) - UpliftLower(i,a)

# ConservativeUplift(i,a)

UpliftLower(i,a)

# ExpectedIncrementalRevenue(i,a)

EstimatedUplift(i,a) × EligibleRevenue(i)

# ExpectedActionCost(i,a)

For discount-type actions:
ExpectedActionCost(i,a) = DiscountAmount(i,a) × P(success | X_i, a)

For non-discount actions:
ExpectedActionCost(i,a) is explicitly represented according to the action configuration.

# ExpectedNetValue(i,a)

ExpectedIncrementalRevenue(i,a) - ExpectedActionCost(i,a)

---

# 10. POLICY OBJECTIVE

The RevPilot MVP operates on a **BOUNDED DECISION WINDOW** (batch processing).

The optimizer selects actions to maximize:

SUM(ExpectedNetValue(i,a) × decision(i,a))

over the finite batch of opportunities, subject to global allocation constraints:

- total intervention budget
- per-action capacity
- portfolio-level limits
- at most one action per opportunity

Prior to optimization, an **Eligibility Engine** evaluates all rules (opportunity state, availability, frequency, configuration) to determine candidate actions. The optimizer MUST NEVER allocate an action to an ineligible opportunity.

Policy Guardrails run after the optimizer to independently validate eligibility and hard safety constraints, rejecting invalid actions but NOT re-optimizing.

## 10.1 DETERMINISTIC TIE-BREAKING

If multiple eligible candidate actions for the same opportunity have identical
`ExpectedNetValue`, the optimizer MUST resolve the tie deterministically using
the following order:

1. maximize ExpectedNetValue
2. if still tied within the documented numerical tolerance, prefer lower ExpectedActionCost
3. if still tied, use the deterministic action priority defined by policy configuration
4. if still tied, use deterministic opportunity/action identifier ordering

The optimizer MUST produce the same allocation when given the same:

- opportunity batch
- eligibility results
- model versions and outputs
- economic estimates
- optimizer version
- policy configuration

This ensures optimization decisions are deterministic and reproducible, subject to the documented numerical tolerance.

---

# 11. NO-ACTION PRINCIPLE

NO_ACTION is a first-class decision.

An opportunity should not be intervened on merely because revenue is at risk.

If expected incremental net value is zero or negative, the optimizer
should prefer NO_ACTION.

---

# 12. CORE USER PERSONA

Primary:

Online merchant / merchant revenue operations team.

Secondary:

Payment operations / growth / finance team.

---

# 13. PRIMARY USER QUESTIONS

The system should answer:

1. How much revenue is at risk?
2. How much is likely to recover naturally?
3. How much is incrementally recoverable?
4. Which interventions create the most value?
5. Where should limited recovery budget be spent?
6. Which opportunities should receive no intervention?
7. What happens if the merchant changes its budget?
8. What happens if discounts are disabled?
9. Which customer segments respond best to each intervention?
10. How much incremental revenue did the policy create?

---

# 14. SUCCESS CRITERIA

The MVP succeeds if it can demonstrate:

1. reliable data pipeline
2. leakage-free uplift estimation
3. economically meaningful optimization
4. policy improvement over naive baselines
5. reproducible evaluation
6. hard financial metrics
7. complete audit trail
8. safe LLM explanation
9. production-quality interface

---

# 15. PRIMARY METRIC

Primary:

Incremental Net Revenue

Secondary:

- policy uplift
- ROI
- policy regret
- calibration
- intervention efficiency
- budget utilization
- unnecessary intervention rate
- treatment-effect estimation error

---

# 16. PRODUCT PRINCIPLE

The product should optimize:

"incremental net value"

not:

"number of recovered transactions."

A ₹10,000 transaction that would have recovered naturally should not be
treated as ₹10,000 of intervention-created revenue.
