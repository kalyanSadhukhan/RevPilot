# RevPilot Data Processing Requirements

This document outlines the strictly required data processing steps supported by the exploratory data analysis.

## 1. General Requirements

- **No Data Leakage:** Any preprocessing transformations (scaling, imputation, encoding) MUST be fit exclusively on the training set and applied to validation/test sets.
- **Outcome Isolation:** Outcome variables (`visit`, `conversion`, `spend`) and exposure/treatment indicators MUST be explicitly excluded from the feature matrix before model training.

## 2. Criteo Uplift Processing

### 2.1 Scale Considerations
- **Memory Management:** The dataset contains ~14 million rows. Processing requires either chunk-based streaming (e.g., Pandas `chunksize`), out-of-core frameworks (e.g., Vaex, Dask, PySpark), or conversion to an optimized columnar format (Parquet/Arrow) before full training.
- **Subsampling:** Development and hyperparameter tuning should utilize a smaller representative subsample to maintain iteration speed.

### 2.2 Feature Engineering
- **Numerical Scaling:** Features `f0` through `f11` have vastly different scales and variances. Standardization (Z-score scaling) or Min-Max scaling is required for scale-sensitive models (e.g., Neural Networks, regularized linear models).
- **Missing Values:** No missing values observed, but a defensive median-imputation step is recommended in the pipeline for robustness.
- **Treatment Mapping:** The `treatment` column is already binary (0/1). No conversion needed.

## 3. Hillstrom MineThatData Processing

### 3.1 Categorical Encoding
- Categorical variables (`history_segment`, `zip_code`, `channel`) must be converted to numerical representations using One-Hot Encoding (OHE) or target encoding.
- Cardinality is extremely low (3 for `zip_code`, 3 for `channel`, 7 for `history_segment`), making standard OHE the preferred, low-dimensional approach.

### 3.2 Feature Engineering
- **Numerical Features:** `recency` and `history` are numerical. `history` has a significant long tail and may benefit from log transformation (`log1p`) or robust scaling.
- **Binary Features:** `mens`, `womens`, `newbie` are already 0/1 binary flags.

### 3.3 Treatment Encoding
- The `segment` column contains three values: "Mens E-Mail", "Womens E-Mail", "No E-Mail".
- To formulate as a standard binary uplift problem per treatment, this must be transformed into specific `T=1` (e.g., Mens E-Mail) vs `T=0` (No E-Mail) datasets, or handled via a multi-treatment estimator.

## 4. Unpermitted Processing

- **No Semantic Enrichment:** Do not attempt to assign real-world business meanings (e.g., "cart value", "payment failure type") to Criteo's anonymized variables.
- **No Test Set Inspection:** All distribution analyses for preprocessing MUST only inform the pipeline structure, not the specific transformation parameters of the final test set.
