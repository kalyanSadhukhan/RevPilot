# Problem Statement

## Problem

Merchants experience revenue leakage when payment attempts fail,
customers abandon checkout, or recurring payments fail.

Traditional recovery systems focus primarily on triggering recovery actions.

The harder economic problem is determining:

- who should receive intervention
- which intervention should be used
- when intervention is worthwhile
- how much intervention capacity should be allocated
- whether recovered revenue was actually incremental

## Core Question

Given a set of revenue-recovery opportunities and a finite intervention
budget:

> Which actions should be taken to maximize incremental net revenue?

## Why Incrementality Matters

Suppose:

Customer A has a 90% probability of recovering without intervention.

Sending a discount may increase recovery to 95%.

The intervention appears successful if the customer pays.

But the incremental recovery probability is only:

5 percentage points.

If the discount costs ₹500, the intervention may destroy value.

Therefore the system must estimate counterfactual outcomes.

## Proposed Solution

RevPilot estimates:

P(recovery without intervention)

and:

P(recovery under each intervention)

and uses the difference to estimate incremental value.

The optimizer then allocates interventions under merchant constraints.
