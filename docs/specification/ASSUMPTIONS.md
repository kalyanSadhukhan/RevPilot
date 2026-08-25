# RevPilot — Assumptions

Version: 1.1

This file records assumptions that are necessary for the MVP but are not
verified proprietary Razorpay facts.

---

# 1. PAYMENT RECOVERY

Assumption:

Different payment failure contexts have different probabilities of recovery
under different interventions.

Reason:

This is the basis of treatment-effect modeling.

Status:

Conceptual assumption requiring validation through data/simulation.

---

# 2. CUSTOMER HETEROGENEITY

Assumption:

Customers respond differently to recovery interventions.

Examples:

- some customers respond well to communication
- some respond well to payment links
- some recover naturally
- some benefit from retry

Status:

Supported conceptually by uplift/personalization literature, but exact
payment-specific effects must not be claimed without evidence.

---

# 3. NATURAL RECOVERY

Assumption:

Some failed payments would recover without intervention.

Therefore intervention success cannot automatically be interpreted as
incremental revenue.

Status:

Core modeling assumption.

---

# 4. INTERVENTION COST

Assumption:

Recovery actions have economic costs.

Examples:

- messaging cost
- discount cost
- operational cost
- retry cost

Exact costs must be configurable.

---

# 5. DISCOUNT COST

Assumption:

A discount reduces net revenue and therefore must be treated as an
economic cost.

---

# 6. MERCHANT BUDGET

Assumption:

Merchants may have finite recovery/intervention budgets.

This is a configurable simulation parameter.

---

# 7. ACTION CAPACITY

Assumption:

Recovery operations may have finite capacity.

Examples:

- maximum messages
- maximum retries
- maximum discounts

---

# 8. SIMULATOR

Assumption:

A synthetic environment is necessary because proprietary intervention-level
payment data is not publicly available.

The simulator assumes a causal Data Generating Process (DGP) where every opportunity has a latent baseline recovery propensity and heterogeneous treatment effects for each action. It generates hidden potential outcomes `Y_i(0)` and `Y_i(a)` which must remain inaccessible to the model.

The simulator must be treated as a controlled evaluation environment, not evidence
of real-world merchant performance.

---

# 9. CUSTOMER LTV

Assumption:

Customer value can be estimated from historical behavior.

The MVP may use a simplified LTV proxy.

---

# 10. ACTION INDEPENDENCE

Initial simulator assumption:

Each opportunity receives at most one intervention per decision cycle.

This may be relaxed in future versions.

---

# 11. MODEL IMPERFECTION

Assumption:

The uplift model will make prediction errors.

The system must therefore evaluate:

- uncertainty
- calibration
- regret
- economic impact

rather than assuming perfect predictions.

---

# 12. IMPORTANT NON-ASSUMPTIONS

The project does NOT assume:

- access to Razorpay proprietary data
- Razorpay merchant recovery rates
- Razorpay intervention costs
- Razorpay internal algorithms
- Razorpay production architecture
- real-world treatment-effect percentages

Any such information must be supported by public evidence before inclusion.
