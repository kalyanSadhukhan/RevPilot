# RevPilot — Specification Hardening Audit (Pass 2)

Version: 1.2

This document represents the final repository-wide semantic consistency audit required to repair known contradictions and disambiguate semantics before implementation.

## 1. Files Modified
- `../specification/PROJECT_SPEC.md`
- `../specification/DOMAIN_MODEL.md`
- `../specification/SCHEMAS.md`
- `../operations/FAILURE_POLICY.md`
- `../operations/IMPLEMENTATION_BLOCKERS.md`
- `../architecture/ARCHITECTURE.md`
- `ARCHITECTURE_DECISIONS.md`
- `COMPONENT_RESPONSIBILITIES.md`
- `../specification/INTERFACES.md`
- `EVALUATION_POLICY.md`
- `GUARDRAILS.md`
- `SPEC_HARDENING_AUDIT.md` (this file)

## 2. Contradictions Found
- `ExpectedActionCost` was loosely defined rather than strictly partitioned by discount vs non-discount.
- "Variance" and "confidence" were conflated with the exact `Uncertainty (UpliftUpper - UpliftLower)` guardrail requirement in `GUARDRAILS.md` and `EVALUATION_POLICY.md`.
- `NO_ACTION` was used ambiguously as a default state without distinguishing between Optimizer-selected, Guardrail-enforced, and Failure-safe paths.
- `TransactionValue` was mistakenly left in a few historical places, risking re-introduction as an economic basis.

## 3. Contradictions Repaired
- Mathematically canonicalized `ExpectedActionCost(i,a) = DiscountAmount(i,a) × P(success | X_i, a)` for discounts inside `../specification/PROJECT_SPEC.md` and `../specification/DOMAIN_MODEL.md`.
- Completely removed ambiguous terms like "variance", "confidence bounds", and "confidence guardrail", strictly enforcing `Uncertainty (UpliftUpper - UpliftLower)`.
- Replaced ambiguous `NO_ACTION` defaults with their explicit intent (e.g., `Failure-safe NO_ACTION`, `Optimizer-selected NO_ACTION`, `Guardrail-enforced NO_ACTION`) across `../specification/INTERFACES.md`, `../operations/FAILURE_POLICY.md`, `../architecture/ARCHITECTURE.md`, `ARCHITECTURE_DECISIONS.md`, and `../operations/IMPLEMENTATION_BLOCKERS.md`.
- Explicitly walled off Oracle and Baselines from the production pipeline within `EVALUATION_POLICY.md` and `../architecture/ARCHITECTURE.md`.
- Disambiguated `ExecutionResult` (action attempted) from `OutcomeRecord` (revenue observed) strictly in `../specification/DOMAIN_MODEL.md` and `../specification/SCHEMAS.md`.

## 4. Contradictions Intentionally Preserved
- `DECISIONS.md:284` states: "TransactionValue may differ if only a portion of the payment is recoverable."
- `SPEC_AUDIT.md` and `SPEC_RESOLUTION_F001-F011.md` refer to `TransactionValue`.
- **Reason:** These references are historical and provide the explicit justification for why `EligibleRevenue(i)` was chosen. They do not leak into production contracts.

## 5. Remaining TBD Blockers
The following behaviors are strictly classified as explicit TBD Blockers and must be resolved by product/business before implementation:
1. **Pipeline failure recovery semantics:** Does the batch retry or skip on component crash?
2. **History Store integrity failure:** What happens if the guardrails are blinded by a database outage?
3. **Outcome latency / missing outcomes:** How does the Outcome Engine handle late-arriving revenue results?
4. **Uncertainty missing-value representation:** How does the system represent unavailable uncertainty (e.g., an infinite interval or `null`)?

## 6. Any Newly Discovered Blocker
- None. The previous blockers comprehensively cover the unstated operational boundaries.

## 7. Confirmation: No Application Code Created
- **Confirmed.** Zero lines of python, sql, or bash application code were created.

## 8. Confirmation: No Business Requirements Invented
- **Confirmed.** Where behavior was unspecified (e.g., Uncertainty missing-value, pipeline retry), it was strictly logged as an explicit TBD blocker rather than invented.

## 9. Confirmation: No Production Capability Added
- **Confirmed.** The semantic repairs simply disambiguated the existing v1.1 architecture and explicitly protected the simulation/evaluation boundaries. No new products or capabilities were modeled.

---
**Status:** The specification is fully repaired and internally consistent. IMPLEMENTATION BLOCKERS remain explicitly isolated and pending resolution.
