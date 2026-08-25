# Methodology

## 1. Opportunity Modeling

Each revenue event is converted into a recovery opportunity.

## 2. Baseline Outcome

Estimate probability of recovery under NO_ACTION.

## 3. Treatment Outcomes

Estimate probability under each eligible intervention.

## 4. Treatment Effect

# TreatmentEffect(a)

## P(Y|a)

P(Y|control)

## 5. Economic Conversion

# ExpectedIncrementalRevenue

TreatmentEffect
×
EligibleRevenue

## 6. Cost

# NetValue

## ExpectedIncrementalRevenue

## InterventionCost

DiscountCost

## 7. Optimization

Select actions maximizing aggregate NetValue under constraints.

## 8. Measurement

Compare resulting policy against:

- random
- fixed-action
- rule-based
- oracle

## 9. Learning

Observed outcomes are fed back into future model-training datasets.

The MVP may simulate this learning loop rather than implementing continuous
online learning.
