# Limitations

RevPilot MVP has the following limitations.

## 1. Synthetic Payment Evaluation

The end-to-end payment environment is synthetic.

Results do not establish real-world merchant performance.

## 2. No Proprietary Razorpay Data

The system does not use internal Razorpay transaction or intervention data.

## 3. Simulator Assumptions

Treatment effects are generated using documented assumptions.

They may not reflect actual merchant populations.

## 4. Offline Evaluation

The MVP does not perform continuous online experimentation.

## 5. Limited Action Set

Only a small number of recovery actions are modeled.

## 6. Single-Intervention Simplification

An opportunity receives at most one intervention in a decision cycle.

## 7. Model Uncertainty

Treatment-effect estimates may be inaccurate.

The system therefore uses uncertainty validation/guardrails.

## 8. Distribution Shift

Real merchants may differ from training/simulation populations.

## 9. Cost Assumptions

Intervention costs may be approximations.

## 10. Causal Identification

Synthetic evaluation provides known ground truth, but does not prove causal
validity on real merchant populations.

---

# Interpretation Rule

Results should be interpreted as:

"Evidence that the proposed policy framework works under the defined
evaluation environment."

They should NOT be interpreted as guaranteed production performance.
