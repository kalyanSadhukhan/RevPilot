# RevPilot

RevPilot is a counterfactual revenue recovery policy engine. It uses causal machine learning (uplift modeling) to estimate the incremental economic value of possible payment recovery interventions, and a deterministic policy optimizer to allocate limited intervention resources toward the highest expected net revenue.

## Architecture Summary

RevPilot enforces a strict physical and logical boundary between **Production** and **Evaluation**:

- **Production Plane (`backend/`):** A deterministic, transaction-safe decision engine (Spring Boot). It encompasses Opportunity Intake, Eligibility, Economic Valuation, the Policy Optimizer, Guardrails, and Intervention History.
- **Evaluation Plane (`simulator/` & `evaluation/`):** An isolated Python ecosystem containing the Simulator (synthetic ground truth generation), the Oracle, and Baselines (B0-B4) used to safely evaluate the core engine without risking actual revenue.

## Technology Stack

- **Core Backend:** Java 21, Spring Boot (Modular Monolith)
- **Database:** PostgreSQL
- **Model Inference:** Python, FastAPI (Lightweight Service)
- **Simulation & Evaluation:** Python, NumPy, Pandas, scikit-learn

## Repository Structure

- `backend/`: Production decision engine (Java/Spring).
- `simulator/`: Synthetic data generation and counterfactual ground truth (Python).
- `evaluation/`: Orchestration for running simulations against baselines (Python).
- `configs/`: Global deployment and infrastructure configurations.
- `scripts/`: Data exploration and standalone utility scripts.
- `docs/`: Extensive project documentation, heavily categorized:
  - `specification/`: Authoritative product and domain semantics. **Start here.**
  - `architecture/`: System design and component boundaries.
  - `operations/`: Failure policies and engineering procedures.
  - `decisions/`: Historical context and changelogs.
  - `audits/`: Integrity checks.
  - `research/`: ML methodology and data exploration.

## Canonical Documentation

The following files inside `docs/specification/` are the authoritative source of truth for the project. Code MUST NOT contradict these documents:
- `PROJECT_SPEC.md`
- `DOMAIN_MODEL.md`
- `SCHEMAS.md`
- `INTERFACES.md`
- `GUARDRAILS.md`
- `DATA_POLICY.md`
- `EVALUATION_POLICY.md`
- `FAILURE_POLICY.md` (Located in `docs/operations/`)

## Current Implementation Status

**PRE-IMPLEMENTATION PHASE**
The repository has completed its semantic specification hardening and architectural refactoring. Implementation code has not yet been written. 

### ⚠️ Known Blockers
The specification is approved for implementation, but the following four explicit business blockers remain intentionally **unresolved**. Developers must safely stub these paths (defaulting to `Failure-safe NO_ACTION`) until a business decision is rendered:
1. Pipeline failure recovery semantics
2. History Store integrity failure
3. Outcome latency / missing outcomes
4. Uncertainty missing-value representation
