# RevPilot — Architecture Audit

Version: 1.1

This document verifies that the generated architecture artifacts strictly align with the project guardrails, specification v1.1, and execution constraints.

## A. Fully Resolved Specification Requirements

- [x] Every PROJECT_SPEC requirement maps to an architectural component.
- [x] Every component has one clearly defined responsibility.
- [x] Every component explicitly defines what it does NOT do.
- [x] Every major interface has defined inputs and outputs (`../specification/SCHEMAS.md`).
- [x] Eligibility occurs before optimization.
- [x] Optimizer performs portfolio allocation.
- [x] Optimizer handles global budget/capacity constraints.
- [x] Guardrails independently validate the optimizer output.
- [x] Guardrails never re-optimize.
- [x] Guardrail rejection produces NO_ACTION.
- [x] NO_ACTION is preserved as a first-class state.
- [x] Bounded decision windows are preserved.
- [x] Intervention history is persistent.
- [x] Intervention history is authoritative for frequency constraints.
- [x] Configuration is externalized.
- [x] Simulator is isolated from production decision logic.
- [x] Public datasets are isolated from production runtime.
- [x] Criteo/Hillstrom are not represented as payment-recovery datasets.
- [x] Training/validation/evaluation DGP separation is preserved.
- [x] Oracle is isolated from production.
- [x] Baselines B0-B4 are isolated from production.
- [x] No undocumented business assumptions were introduced.
- [x] No undocumented financial assumptions were introduced.
- [x] No new product capability was invented.
- [x] No implementation code was created.

## B. Intentionally Open Implementation Details

The following are NOT blockers and are intentionally left open for implementation decisions:
- **Bounded Decision Window Scheduling:** Trigger mechanism (cron vs threshold).
- **Sync/Async Execution:** Interface transport mechanism.
- **Relational History Store Schema:** Exact foreign keys and normalized SQL tables.

## C. Genuine Unresolved Specification Blockers

The following gaps are genuine specification requirements missing from the authoritative documents and MUST be resolved before system implementation:
1. **Pipeline Component Recovery:** The exact recovery semantic (retry, skip, halt) if a component (e.g., Uplift Engine) fails mid-batch.
2. **History Store Integrity Failure:** The exact behavior if the History Store crashes, blinding guardrails.
3. **Outcome Latency Handling:** Behavior for late-arriving outcomes in the Outcome Engine.
