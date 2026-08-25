# RevPilot — Economic Consistency Audit

Version: 1.1

This document records the audit and enforcement of the `EligibleRevenue(i)` basis across the RevPilot specification.

## 1. Objective
Ensure that `ExpectedIncrementalRevenue` is consistently defined as `EstimatedUplift(i,a) × EligibleRevenue(i)`. Replace or remove obsolete references to `TransactionValue`.

## 2. Occurrences Audited & Found
A codebase-wide search for `TransactionValue` was performed.

- `AGENTS.md:105`: Found `EstimatedTreatmentEffect(i,a) × TransactionValue(i)`. **[CONTRADICTION]**
- `COMPONENT_RESPONSIBILITIES.md:27`: Found `expected net value using the transaction value`. **[CONTRADICTION]**
- `../specification/INTERFACES.md:10`: Found `transaction_value` as required input field. **[CONTRADICTION]**
- `DECISIONS.md:284`: Found "TransactionValue may differ if only a portion of the payment is recoverable." **[NO CONTRADICTION]** (Explains the reasoning).
- `SPEC_AUDIT.md` & `SPEC_RESOLUTION_F001-F011.md`: Historical files containing the resolution debate. **[NO CONTRADICTION]**

## 3. Corrections Made
- `AGENTS.md`: Replaced `TransactionValue(i)` with `EligibleRevenue(i)`.
- `COMPONENT_RESPONSIBILITIES.md`: Replaced `transaction value` with `eligible revenue` in the Economic Valuation Layer responsibility.
- `../specification/INTERFACES.md`: Replaced `transaction_value` with `eligible_revenue` in the Opportunity Intake schema.

## 4. Final Authoritative Equations
- **Expected Incremental Revenue (EIR):** `EstimatedUplift(i,a) × EligibleRevenue(i)`
- **Expected Action Cost (EAC):** Derived from Action definition and `p(success|treatment)`.
- **Expected Net Value (ENV):** `EIR - EAC`

The specification is now economically consistent.
