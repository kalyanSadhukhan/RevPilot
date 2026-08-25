# Data Methodology

## Data Strategy

RevPilot uses a layered data strategy.

### Layer 1 — Causal/Uplift Validation

Public randomized datasets.

Purpose:

Validate whether uplift models can identify heterogeneous treatment effects.

### Layer 2 — Customer Behavior

Public customer/retail datasets.

Purpose:

Construct realistic customer behavioral features.

### Layer 3 — Payment Domain

Public transaction/payment datasets.

Purpose:

Construct realistic payment event distributions.

### Layer 4 — Synthetic Payment Environment

Purpose:

Create controlled ground-truth counterfactuals.

---

# Why Synthetic Data Is Necessary

Proprietary payment-provider intervention data is generally unavailable
publicly.

The simulator therefore allows controlled evaluation.

The simulator is not presented as real-world evidence.

---

# Data Integrity

Every dataset must include provenance.

Every transformation must be documented.

Every experiment must identify which dataset was used.

---

# Important Distinction

Prediction validity:

Can we predict customer outcomes?

Causal validity:

Can we estimate incremental impact?

Economic validity:

Can we allocate resources profitably?

These are separate evaluation questions.
