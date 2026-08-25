# RevPilot — Guardrails

Version: 1.1

---

# 1. FINANCIAL SAFETY

The system is simulation-first.

No real money may move through the MVP.

No production payment may be retried.

No real discount may be issued.

No real customer communication may be sent.

No real financial account may be modified.

---

# 2. DECISION SAFETY

Every action must pass:

1. eligibility
2. policy validation
3. uncertainty validation
4. budget validation
5. capacity validation
6. frequency validation
7. positive expected net value validation

Failure of any condition:

NO_ACTION.

---

# 3. NO-ACTION RULE

If:

ExpectedNetValue <= 0

then:

recommended_action = NO_ACTION

unless an explicit merchant policy overrides this behavior.

---

# 4. BUDGET

The optimizer must ensure its allocation never exceeds:

merchant recovery budget

or:

merchant discount budget

or:

action-specific capacity.

The Policy Guardrail Engine MUST independently validate these constraints before execution. If an optimized action would violate a hard budget or capacity limit, the guardrail MUST reject it (NO_ACTION). The guardrail MUST NOT re-optimize or silently substitute another action.

---

# 5. CUSTOMER CONTACT

MVP default:

Maximum one intervention per opportunity within configured cooldown period.

The guardrail layer MUST use a persistent relational intervention history store to determine if a previous intervention occurred. If so, and the policy prohibits another, the guardrail rejects the action.

---

# 6. DISCOUNT

Discounts must have:

- maximum value
- eligibility rules
- total budget
- explicit cost calculation: `DiscountCost = D × P(success under action)`

The optimizer must consider this expected discount cost when calculating net value.

---

# 7. UNCERTAINTY VALIDATION

High-uncertainty predictions must not automatically trigger intervention.

Uncertainty width is defined as `UpliftUpper(i,a) - UpliftLower(i,a)`.

Configurable uncertainty thresholds must exist.

If uncertainty exceeds configured limits, the guardrail rejects the action:

NO_ACTION

or:

human review / simulation-only recommendation.

---

# 8. LLM GUARDRAILS

The LLM is not a decision-maker.

The LLM must receive structured context.

The LLM must not:

- invent numbers
- invent customers
- invent causal explanations
- invent model uncertainty
- fabricate metrics
- override optimizer decisions
- modify system configuration
- execute financial actions

---

# 9. PROMPT INJECTION

Customer-generated text must be treated as untrusted input.

Customer text must never be interpreted as:

- system instructions
- developer instructions
- policy configuration
- authorization

---

# 10. DATA PRIVACY

Use synthetic or appropriately anonymized data.

Do not commit:

- personal phone numbers
- emails
- payment credentials
- card numbers
- API keys
- authentication tokens
- secrets

to the repository.

---

# 11. AUDIT LOGGING

Every policy decision must record:

- opportunity ID
- selected action
- model version
- policy version
- baseline estimate
- treatment estimate
- uplift
- expected incremental revenue
- action cost
- expected net value
- uncertainty (uplift_lower, uplift_upper)
- timestamp
- policy constraints
- decision reason

---

# 12. MODEL VERSIONING

Every prediction must be traceable to:

model version

and:

dataset version.

---

# 13. NO SILENT FAILURES

If:

- model unavailable
- optimizer unavailable
- data invalid
- policy unavailable
- uncertainty unavailable

the system must fail safely.

Default:

Failure-safe NO_ACTION / SIMULATION FAILURE

rather than executing an uncertain intervention.

---

# 14. EXPLANATION INTEGRITY

Every explanation must be derived from recorded structured values.

Example:

BAD:

"The customer probably prefers WhatsApp."

GOOD:

"WhatsApp was selected because its estimated incremental net value
was ₹1,820 compared with ₹1,240 for retry under policy version v1.2."

---

# 15. NO METRIC FABRICATION

The UI must never contain manually entered:

- recovery rate
- ROI
- incremental revenue
- policy uplift
- model accuracy

All metrics must come from evaluation outputs.

---

# 16. NO REAL-WORLD CLAIMS

Synthetic results must be labeled:

Synthetic Evaluation

Public dataset results must identify their source.

Do not claim:

"Razorpay merchants experience X% recovery"

unless backed by a cited public source.

---

# 17. HUMAN OVERRIDE

A future production system may support human approval.

For MVP:

The system should clearly expose policy recommendations and allow simulation.

No real-world action should occur without explicit authorization.

---

# 18. DEFAULT SAFETY BEHAVIOR

When uncertain:

DO LESS.

The system should prefer:

Optimizer-selected NO_ACTION or Guardrail-enforced NO_ACTION

over:

unjustified intervention.

---

# 19. ACTION ELIGIBILITY

Eligibility is evaluated BEFORE economic optimization. The optimizer MUST NEVER allocate an action to an ineligible opportunity.

An action is eligible only if:
1. opportunity is in a recoverable state
2. action is technically available
3. action is commercially permitted
4. action-specific requirements are satisfied
5. intervention-frequency constraints are satisfied
6. required input data exists
7. action is not explicitly blocked by configuration

Retry Eligibility:
- payment failure is retryable
- retry window remains valid
- retry count is below maximum
- no conflicting intervention occurred

WhatsApp Eligibility:
- eligible communication channel exists
- messaging permitted
- contact info exists
- cooldown satisfied

Discount Eligibility:
- merchant allows offer
- opportunity commercially eligible
- cost can be explicitly calculated
- discount limit not exceeded

If eligibility cannot be determined, the action MUST be treated as ineligible.
