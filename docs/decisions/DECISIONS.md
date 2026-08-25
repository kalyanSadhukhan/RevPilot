# RevPilot — Architecture & Product Decisions

Version: 1.1

This document records important project decisions.

New architectural or methodological decisions must be added here.

---

# DEC-001 — Product Positioning

Date: 2026-08-24

Decision:

RevPilot is positioned as a revenue recovery policy and optimization layer,
not as another autonomous recovery agent.

Reason:

Existing payment platforms already provide recovery execution capabilities.

RevPilot focuses on counterfactual impact estimation, economic allocation,
and incrementality measurement.

Status:

ACCEPTED

---

# DEC-002 — Primary Optimization Objective

Decision:

Optimize expected incremental net revenue.

Reason:

Raw recovered revenue does not distinguish naturally recovered revenue
from intervention-created revenue.

Status:

ACCEPTED

---

# DEC-003 — NO_ACTION

Decision:

NO_ACTION is a valid and first-class policy action.

Reason:

Intervening unnecessarily can create cost without incremental value.

Status:

ACCEPTED

---

# DEC-004 — Simulation-First

Decision:

The MVP will not perform real financial transactions.

Reason:

Safety, hackathon scope, and absence of production infrastructure.

Status:

ACCEPTED

---

# DEC-005 — Public Data Strategy

Decision:

Use multiple data sources with separate purposes instead of pretending
there is one public payment-recovery dataset.

Purposes:

- uplift methodology
- customer behavior
- payment-domain calibration
- controlled end-to-end evaluation

Status:

ACCEPTED

---

# DEC-006 — Counterfactual Ground Truth

Decision:

Synthetic evaluation environments may generate hidden potential outcomes.

These outcomes must never be exposed as model features.

Reason:

Required for honest policy evaluation.

Status:

ACCEPTED

---

# DEC-007 — LLM Role

Decision:

The LLM is an explanation and analytical interface.

It is not the policy decision-maker.

Reason:

Economic decisions should be deterministic, auditable, and testable.

Status:

ACCEPTED

---

# DEC-008 — Modular Architecture

Decision:

Use a modular architecture rather than prematurely adopting microservices.

Reason:

The MVP needs clarity and testability rather than distributed complexity.

Status:

ACCEPTED

---

# DEC-009 — Model Selection

Decision:

No specific uplift algorithm is permanently mandated before experimentation.

Candidate approaches may include:

- S-Learner
- T-Learner
- X-Learner
- DR-Learner
- causal forests

The final method must be selected based on validation performance,
interpretability, computational cost, and implementation complexity.

Status:

ACCEPTED

---

# DEC-010 — Evaluation Baselines

Decision:

Final evaluation must include:

- random
- fixed-action
- rule-based
- RevPilot
- oracle where possible

Reason:

A model has no meaningful value claim without comparison.

Status:

ACCEPTED

---

# DEC-011 — Metric Integrity

Decision:

All final metrics must be generated programmatically.

No manual performance numbers are permitted.

Status:

ACCEPTED

---

# DEC-012 — Simulator Freeze

Decision:

The simulator must be versioned and frozen before final evaluation.

Any subsequent change requires a new simulator version and new evaluation.

Status:

ACCEPTED

---

# DEC-013 — Real Merchant Data

Decision:

The project will not depend on obtaining real merchant data.

If legitimately available, real anonymized data may be added as an optional
validation layer.

Status:

ACCEPTED

---

---

# DEC-014 — Optimizer vs Policy Guardrails

Decision:

The Policy Optimizer produces the optimal allocation subject to global constraints. The Policy Guardrails validate action eligibility and hard safety constraints independently, rejecting invalid actions without re-optimizing.

Reason:

Clarifies architectural boundary. Guardrails are a safety boundary, not a second optimizer.

Status:

ACCEPTED

---

# DEC-015 — Bounded Decision Window

Decision:

The MVP operates on a bounded decision window (batch processing) for joint optimization.

Reason:

Allows portfolio-level allocation of scarce recovery resources without the complexity of a real-time distributed pacing system.

Status:

ACCEPTED

---

# DEC-016 — EligibleRevenue as Authoritative Base

Decision:

`EligibleRevenue(i)` is the authoritative economic variable for calculating Expected Incremental Revenue.

Reason:

TransactionValue may differ if only a portion of the payment is recoverable.

Status:

ACCEPTED

---

# DEC-017 — Multiple Simulator DGPs

Decision:

The simulator uses a causal framework with potential outcomes. Separate DGP configurations MUST be used for training, validation, evaluation, and stress testing.

Reason:

Prevents simulator leakage where the model reverse-engineers the synthetic environment.

Status:

ACCEPTED

---

# DEC-018 — Versioned Configuration

Decision:

Business constraints and parameters are driven by versioned configuration files (`policy.yaml`, `constraints.yaml`, `simulator.yaml`, `evaluation.yaml`).

Reason:

Ensures reproducibility and separates business policy from model logic.

Status:

ACCEPTED

---

# CHANGE LOG

Future decisions should follow:

DEC-XXX

Date:

Decision:

Reason:

Alternatives considered:

Impact:

Status:
