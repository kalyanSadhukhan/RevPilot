# RevPilot — Failure Policy

Version: 1.1

This document specifies the exact safety boundaries and failure semantics for the RevPilot architecture. It strictly prohibits silent workarounds, unauthorized retries, or invented compensation behaviors.

Every failure behavior is strictly classified as one of:
**[A]** Fully specified behavior
**[B]** Explicit TBD blocker
**[C]** Implementation detail

---

## 1. Component Failure Semantics

### 1.1 Invalid Opportunity
- **Affected Scope:** Single opportunity.
- **Resulting State:** Opportunity excluded from the batch.
- **NO_ACTION Produced:** N/A (dropped entirely).
- **Batch Continues:** Yes.
- **Execution Permitted:** No.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.2 Missing Eligibility Context
- **Affected Scope:** Single opportunity.
- **Resulting State:** Evaluation fails safely.
- **NO_ACTION Produced:** Yes (Failure-safe NO_ACTION).
- **Batch Continues:** Yes.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.3 Eligibility Evaluation Failure (Component Crash)
- **Affected Scope:** Entire Batch.
- **Resulting State:** Pipeline halts for the batch.
- **NO_ACTION Produced:** All opportunities default to `Failure-safe NO_ACTION`.
- **Batch Continues:** No.
- **Logged:** Yes.
- **Retry Behavior:** **[B] Explicit TBD blocker**.

### 1.4 Feature Preparation Failure
- **Affected Scope:** Single opportunity.
- **Resulting State:** Opportunity is assigned `Failure-safe NO_ACTION` as the sole candidate action.
- **Batch Continues:** Yes.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.5 Uplift Estimation Failure
- **Affected Scope:** Single candidate action / Single opportunity.
- **Resulting State:** `UpliftEstimate` = 0.
- **NO_ACTION Produced:** The expected net value becomes <= 0, resulting in Optimizer-selected NO_ACTION.
- **Batch Continues:** Yes.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.6 Uncertainty Estimation Failure
- **Affected Scope:** Single candidate action.
- **Resulting State:** TBD.
- **NO_ACTION Produced:** TBD.
- **Classification:** **[B] Explicit TBD blocker**. (The canonical representation for unavailable uncertainty must be defined by the business).

### 1.7 Economic Valuation Failure
- **Affected Scope:** Single candidate action.
- **Resulting State:** `ExpectedNetValue` = 0.
- **Batch Continues:** Yes.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.8 Optimizer Failure
- **Affected Scope:** Entire Batch.
- **Resulting State:** The optimizer fails to produce an allocation.
- **NO_ACTION Produced:** The entire batch defaults to `Failure-safe NO_ACTION`.
- **Execution Permitted:** No active interventions permitted.
- **Logged:** Yes.
- **Retry Behavior:** **[B] Explicit TBD blocker**.

### 1.9 Invalid Optimizer Allocation
- **Affected Scope:** Entire Batch.
- **Resulting State:** If constraints are breached, guardrails intercept.
- **NO_ACTION Produced:** Guardrails reject specific invalid actions to Guardrail-enforced `NO_ACTION`.
- **Batch Continues:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.10 Guardrail Rejection
- **Affected Scope:** Single opportunity.
- **Resulting State:** Proposed action is overridden to Guardrail-enforced `NO_ACTION`.
- **Batch Continues:** Yes.
- **Execution Permitted:** Only the `NO_ACTION` path.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.11 Guardrail Engine Failure (Component Crash)
- **Affected Scope:** Entire Batch.
- **Resulting State:** Safety cannot be guaranteed.
- **NO_ACTION Produced:** Entire batch defaults to Failure-safe `NO_ACTION`.
- **Execution Permitted:** No.
- **Logged:** Yes.
- **Retry Behavior:** **[B] Explicit TBD blocker**.

### 1.12 Execution Failure
- **Affected Scope:** Single opportunity.
- **Resulting State:** ExecutionResult status = FAILURE.
- **NO_ACTION Produced:** N/A.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### 1.13 Outcome Recording Failure
- **Affected Scope:** Single opportunity.
- **Resulting State:** Outcome is lost or queued.
- **Logged:** Yes.
- **Retry/Late Arrival Behavior:** **[B] Explicit TBD blocker**.

### 1.14 Intervention History Store Failure
- **Affected Scope:** Entire System.
- **Resulting State:** If the history store cannot be read, guardrails cannot establish historical safety constraints.
- **Execution Permitted:** No. All active interventions MUST NOT proceed.
- **Logged:** Yes.
- **Retry Behavior:** **[B] Explicit TBD blocker**.

### 1.15 Simulator Failure
- **Classification:** **[C] Implementation detail** (Testing infrastructure).

### 1.16 Evaluation Failure
- **Classification:** **[C] Implementation detail** (Testing infrastructure).

### Missing Uplift Estimate

- **Affected Scope:** Single candidate action / Single opportunity.
- **Resulting State:** Candidate action is treated as unavailable.
- **NO_ACTION Produced:** If no other eligible candidate action remains,
  the opportunity receives Optimizer-selected `NO_ACTION`.
- **Batch Continues:** Yes.
- **Logged:** Yes.
- **Classification:** **[A] Fully specified behavior**.

### Missing Uncertainty Interval

- **Affected Scope:** Single candidate action / Single opportunity.
- **Resulting State:** TBD (The canonical representation for unavailable uncertainty must be defined by the business).
- **Classification:** **[B] Explicit TBD blocker**.