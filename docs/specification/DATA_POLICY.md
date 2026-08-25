# RevPilot — Data Policy

Version: 1.1

---

# 1. DATA CATEGORIES

RevPilot uses four distinct data categories.

## Category A — Public randomized/uplift datasets

Purpose:

Validate causal/uplift methodology.

Examples:

- Criteo Uplift
- other publicly documented RCT/uplift datasets

These datasets are NOT payment datasets.

---

## Category B — Public payment/customer datasets

Purpose:

Understand payment/customer behavior and calibrate simulation.

Examples may include:

- PaySim
- public subscription datasets
- public transaction datasets

These datasets must not automatically be treated as causal recovery datasets.

---

## Category C — Synthetic payment simulation data

Purpose:

End-to-end controlled evaluation.

This data contains known hidden potential outcomes.

---

## Category D — Real merchant data

Only allowed if:

- legally/explicitly provided
- appropriately anonymized
- provenance documented
- use permitted

The project must not depend on obtaining Category D data.

---

# 2. DATA PROVENANCE

Every dataset must have metadata:

- dataset name
- source
- URL/reference
- license
- download date
- version
- intended purpose
- known limitations
- preprocessing performed

---

# 3. DATASET PURPOSE SEPARATION

Do not merge datasets merely because they contain similar columns.

Each dataset must have a declared purpose:

- methodology validation
- feature calibration
- simulator calibration
- final evaluation
- exploratory analysis

---

# 4. CRITEO DATA

If Criteo Uplift is used:

Use the corrected unbiased version where available.

Document:

- dataset version
- row count
- treatment structure
- feature structure
- known leakage concerns
- preprocessing

Do not represent Criteo outcomes as payment outcomes.

---

# 5. PAYMENT DATA

Public payment datasets are used primarily for:

- transaction distributions
- failure-type patterns
- amount distributions
- customer behavior patterns

Unless the dataset explicitly contains randomized interventions,
it must NOT be used to claim causal intervention effectiveness.

---

# 6. SYNTHETIC DATA

Synthetic data must include:

- generator version
- random seed
- configuration
- generation timestamp
- simulator version

Synthetic data must be reproducible.

---

# 7. HIDDEN POTENTIAL OUTCOMES

The simulator uses a causal simulation framework. For every opportunity i and action a, it generates hidden potential outcomes:

    Y_i(0)
    Y_i(a)

The simulator generates a latent baseline recovery propensity `p_base(i)`.
Each action produces a heterogeneous treatment effect `tau(i,a)`.
The outcome is defined as:
    P(Y_i(a)=1) = clip(p_base(i) + tau(i,a), 0, 1)

These potential outcomes and latent variables MUST never enter model features. Only the selected treatment and observed outcome may be exposed to training/evaluation pipelines.

---

# 8. TRAIN / VALIDATION / TEST

Data must be separated into:

- training
- validation
- final test

The simulator MUST support separate DGP configurations for training, validation, evaluation, and stress testing. The evaluation DGP MUST NOT be identical to the training DGP to prevent simulator leakage.

The final test set must remain untouched during model development.

---

# 9. TEMPORAL LEAKAGE

Where timestamps exist, future information must not be used to predict
past decisions.

Features must represent information available at decision time.

---

# 10. POST-TREATMENT LEAKAGE

Do not use:

- recovery outcome
- post-intervention events
- later transaction behavior
- post-treatment communication responses

as features for the original intervention decision.

---

# 11. FEATURE REGISTRY

Every feature must document:

- name
- definition
- source
- data type
- availability time
- leakage risk
- transformation
- intended purpose

---

# 12. DATA QUALITY

Validate:

- null rates
- duplicates
- impossible amounts
- invalid timestamps
- invalid treatment labels
- inconsistent outcomes
- extreme outliers

---

# 13. NO DATA FABRICATION

Do not invent external datasets.

Do not cite nonexistent papers.

Do not claim a dataset contains fields that it does not contain.

If a required dataset cannot be obtained:

STOP and report the limitation.
