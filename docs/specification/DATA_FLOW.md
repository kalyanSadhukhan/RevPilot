# RevPilot — Data Flow Architecture

This document outlines the data lifecycle and operational execution flow for RevPilot.

## 1. Operational Execution Flow (Bounded Window)

The production architecture operates on a **Bounded Decision Window**.

1. **Window Trigger (TBD):** An external scheduling mechanism initiates the batch window.
2. **Batch Assembly:** The Opportunity Intake component gathers all relevant failed payment events within the time window to form a discrete "Batch".
3. **Pipelining:** The batch flows synchronously or asynchronously (TBD) through Eligibility, Feature Prep, Uplift Estimation, and Economic Valuation.
4. **Optimization:** The Policy Optimizer receives the entire batch matrix (Opportunities $\times$ Expected Net Values) alongside global constraints. It allocates interventions globally across the batch.
5. **Guardrailing:** The Policy Guardrail Engine validates the optimizer's allocation sequentially or in parallel, querying the Intervention History Store to enforce cooldowns and frequency caps.
6. **Execution & Persistence:** Validated actions are executed. The Outcome Engine logs results to the Intervention History Store, which persists the history across future windows.

## 2. Dataset Data Lifecycle (Research Plane)

In accordance with Data Plane Separation, the public datasets (Criteo Uplift v2.1, Hillstrom MineThatData) follow a strict lifecycle completely isolated from the Production Decision Plane.

### Phase 1: RAW
- Data acquired and stored immutably.
- No transformations applied.
- Excluded from Git.

### Phase 2: VALIDATION
- Checksums verified.
- Missing values and schema consistency verified against manifest.

### Phase 3: DATASET-SPECIFIC PROCESSING
- **Hillstrom:** Categorical encoding (One-Hot Encoding), treatment mapping.
- **Criteo:** Feature scaling (e.g., Z-score, Min-Max), streaming/batch memory optimizations.
- Processing is specific to the dataset and is NOT enforced universally. Scaling is only applied if required by the selected model class.

### Phase 4: MODEL-READY REPRESENTATION
- Strict separation of feature matrix ($X$) from treatment ($T$) and outcome ($Y$) vectors.
- Strict train/validation/test splits applied according to `config/evaluation.yaml`.
- All transformations (imputation, scaling) are strictly fit on the training subset to prevent data leakage.

### Phase 5: MODEL / UPLIFT ENGINE
- Model training, tuning, and methodological benchmarking.
- Output artifacts (e.g., performance metrics, trained weights) may optionally be loaded into the Production Counterfactual Engine, but the raw data NEVER crosses the boundary.
