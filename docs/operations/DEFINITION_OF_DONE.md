# RevPilot — Definition of Done

Version: 1.1

A feature is NOT complete merely because it runs.

---

# DATA

- [ ] Schema documented
- [ ] Provenance documented
- [ ] Validation implemented
- [ ] Leakage checked
- [ ] Version recorded

---

# ML

- [ ] Training pipeline reproducible
- [ ] Validation implemented
- [ ] Test set isolated
- [ ] Baseline comparison available
- [ ] Metrics generated programmatically
- [ ] Model version recorded

---

# OPTIMIZER

- [ ] Bounded decision window processing tested
- [ ] Global budget/capacity allocation tested
- [ ] Objective function tested
- [ ] No-action tested
- [ ] Negative-value action rejected
- [ ] Deterministic behavior tested

---

# GUARDRAILS

- [ ] Action eligibility evaluated before optimization
- [ ] Intervention history persistence verified
- [ ] Hard budget/capacity limits independently validated
- [ ] Uncertainty threshold validated

---

# SIMULATOR

- [ ] Seeded
- [ ] Reproducible
- [ ] Causal DGP implemented (propensity, heterogeneous treatment effects)
- [ ] Hidden potential outcomes protected
- [ ] Separate DGPs for training, validation, and evaluation
- [ ] Distribution documented

---

# BACKEND

- [ ] API contract documented
- [ ] Validation implemented
- [ ] Errors handled
- [ ] Audit logging implemented
- [ ] No business logic in controllers

---

# FRONTEND

- [ ] No hardcoded metrics
- [ ] Loading states
- [ ] Error states
- [ ] Empty states
- [ ] Responsive layout
- [ ] Accessible controls
- [ ] Data sourced from backend

---

# AI ANALYST

- [ ] Structured context only
- [ ] No financial execution
- [ ] No policy override
- [ ] No fabricated metrics
- [ ] Unknown-answer behavior
- [ ] Prompt injection protection

---

# SECURITY

- [ ] No secrets committed
- [ ] Environment variables used
- [ ] Input validation
- [ ] Authentication boundary documented
- [ ] Sensitive data handling documented

---

# EVALUATION

- [ ] Baselines B0-B4 executed
- [ ] RevPilot executed
- [ ] Oracle executed where possible
- [ ] Distribution shift scenarios (A, B, C) executed
- [ ] Final test frozen
- [ ] Results reproducible
- [ ] Failure analysis completed

---

# CONFIGURATION

- [ ] `policy.yaml` implemented
- [ ] `constraints.yaml` implemented
- [ ] `simulator.yaml` implemented
- [ ] `evaluation.yaml` implemented
- [ ] No hardcoded business logic

---

# DOCUMENTATION

- [ ] README updated
- [ ] Architecture updated
- [ ] Assumptions updated
- [ ] Decisions updated
- [ ] Evaluation report generated
- [ ] Limitations documented
