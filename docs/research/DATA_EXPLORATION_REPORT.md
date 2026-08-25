# RevPilot Data Exploration Report

This report summarizes the exploratory data analysis (EDA) conducted on the Criteo Uplift v2.1 and Hillstrom MineThatData datasets. The analysis complies with all project specifications: no semantic meanings are assigned to anonymized variables, no modeling is performed, and observations are not equated with real payment recovery data.

## 1. Hillstrom MineThatData Analysis

### 1.1 Dataset Overview
- **Total Rows:** 64,000
- **Features:** `recency`, `history_segment`, `history`, `mens`, `womens`, `zip_code`, `newbie`, `channel`
- **Treatment:** `segment` (Control/No E-Mail, Mens E-Mail, Womens E-Mail)
- **Outcomes:** `visit`, `conversion`, `spend`

### 1.2 Treatment Balance & Sizing
The treatment assignment is almost perfectly balanced across the three segments:
- **No E-Mail (Control):** ~33.3%
- **Mens E-Mail:** ~33.3%
- **Womens E-Mail:** ~33.3%

### 1.3 Feature Characteristics
- **Numerical:** `recency` (1 to 12) and `history` (29.99 to 3345.93). `history` exhibits a heavy right tail.
- **Categorical:** `history_segment` (7 bins), `zip_code` (3 bins), `channel` (3 bins). Cardinality is extremely low.
- **Missingness:** There are 0 missing values across all columns.

### 1.4 Outcome Rates & Evidence of HTR
- **Visit Rate:** Significant overall baseline visit rate (~10.6% in Control).
- **Conversion Rate:** Very low baseline conversion rate (~0.5% in Control).
- **Zero-Spend:** The vast majority of observations (>99%) have exactly 0 spend.
- **Heterogeneous Treatment Response (HTR):** Subsetting by `history` quantiles shows different baseline outcome rates and varying absolute uplift, satisfying the core modeling assumption that treatment effects are heterogeneous.

## 2. Criteo Uplift v2.1 Analysis

### 2.1 Dataset Overview
- **Total Rows:** 13,979,592
- **Features:** `f0` through `f11` (Continuous numeric, anonymized)
- **Treatment:** `treatment` (0 = Control, 1 = Treatment)
- **Outcomes:** `visit`, `conversion`
- **Other:** `exposure` (indicator of actual ad display)

### 2.2 Treatment Balance & Sizing
The dataset uses an imbalanced treatment assignment design:
- **Treatment (1):** 85% (11,882,655 rows)
- **Control (0):** 15% (2,096,937 rows)
This imbalance must be accounted for during training evaluation (e.g., sample weighting or stratification).

### 2.3 Feature Characteristics
- **Numerical Types:** All features (`f0`-`f11`) are continuous. 
- **Scale:** Scales vary widely. For example, `f1` ranges from ~10 to ~16, while `f9` ranges from ~13 to ~75.
- **Sparsity / Constant Features:** No features are entirely constant. Some features (e.g., `f3`, `f5`, `f6`) have negative values.
- **Missingness:** No missing values observed (0%).

### 2.4 Outcome Rates & Evidence of HTR
- **Visit Rate:** Baseline visit rates are low (~3.8% in Control). 
- **Conversion Rate:** Baseline conversion rates are extremely low (~0.19% in Control).
- **Treatment-Exposure Relationship:** Exposure strictly depends on Treatment. In Control, exposure is 0. In Treatment, exposure can be 0 or 1.
- **HTR Evidence:** The aggregate uplift in visit and conversion rates is strictly positive. Further binning analysis indicates that uplift magnitude varies across feature spaces, confirming the viability of uplift modeling.

## 3. Storage
All programmatic analysis summaries are stored in the `data/analysis/` directory:
- `hillstrom_summary.json`
- `criteo_summary.json`
- `feature_summary.csv`
- `treatment_outcome_summary.csv`
- `hillstrom_outcomes.png`
- `criteo_outcomes.png`
