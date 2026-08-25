# RevPilot — Implementation Blockers

Version: 1.1

This document lists genuine unresolved specification gaps that require business or product clarification before the system can be fully implemented. 

It explicitly excludes implementation, infrastructure, and design details that have been intentionally left open (e.g., database schema, task scheduling mechanisms).

---

## 1. Unresolved Specifications & Architectural Gaps

### 1.1 Pipeline Failure Recovery Semantics
- **Gap:** The specification mandates that component failures must be logged, but it does not specify the exact recovery/compensation policy for the batch pipeline if a component fails unexpectedly.
- **Affected Boundary:** Entire RevProduction Decision Pipeline.
- **Questions:** 
  - If the Counterfactual Engine fails to estimate uplift for one opportunity in a batch, should that single opportunity default to `Failure-safe NO_ACTION`, or should the entire batch fail?
  - If the Optimizer fails to produce a valid portfolio allocation for a batch, does the entire batch default to `Failure-safe NO_ACTION`, or is it retried in the next window?
- **Status:** TBD (Blocker). The system safely defaults to `Failure-safe NO_ACTION` upon catastrophic failure, but explicit retry/skip semantics must be defined by the specification.

### 1.2 History Store Integrity Failure
- **Gap:** The exact behavior if the History Store crashes, thereby blinding the guardrail frequency checks.
- **Affected Boundary:** Guardrail Engine → Execution Layer.
- **Status:** TBD (Blocker). Active intervention execution MUST NOT proceed, but retry behavior is undefined.

### 1.3 Outcome Latency Handling
- **Gap:** Behavior for late-arriving outcomes or missing outcomes in the Outcome Engine.
- **Status:** TBD (Blocker). No specific latency SLA or missing outcome policy is defined.

### 1.4 Uncertainty Missing Value Representation
- **Gap:** The canonical representation for unavailable uncertainty (e.g., when a model cannot produce an interval) is undefined.
- **Affected Boundary:** Counterfactual Engine → Economic Valuation.
- **Status:** TBD (Blocker).

---

## 2. Intentionally Open Implementation Details (Non-Blockers)

The following items are intentionally left to the implementer and do **NOT** block the architecture:
1. **Bounded Decision Window Scheduling:** The exact trigger mechanism (cron, event threshold) for batch processing is an Open Design Detail.
2. **Sync/Async Interfaces:** The execution/transport mechanism for the component interfaces is an Open Interface Detail.
3. **History Store Schema:** The exact relational tables, primary keys, and indices are Implementation Details.
