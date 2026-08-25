# RevPilot Data Acquisition Report

This report documents the dataset acquisition phase for RevPilot.

## 1. Acquired Datasets

The following datasets have been successfully acquired and registered:

### 1.1 Kevin Hillstrom MineThatData E-Mail Analytics
- **Authoritative Source:** [http://www.minethatdata.com/Kevin_Hillstrom_MineThatData_E-MailAnalytics_DataMiningChallenge_2008.03.20.csv](http://www.minethatdata.com/Kevin_Hillstrom_MineThatData_E-MailAnalytics_DataMiningChallenge_2008.03.20.csv)
- **Version/Release:** 2008.03.20
- **License/Usage Restrictions:** Public (available for research/educational use)
- **Acquisition Method:** Direct download via `curl`. Raw data left immutable and uncompressed.
- **Checksum (SHA-256):** `0e5893329d8b93cefecc571777672028290ab69865718020c78c7284f291aece`
- **Location:** `data/raw/hillstrom/hillstrom.csv`

**Profile Summary:**
- **Rows:** 64,000
- **Columns:** 12
- **Schema:** 
  - Observed Features: `recency`, `history_segment`, `history`, `mens`, `womens`, `zip_code`, `newbie`, `channel`
  - Treatment Variable: `segment` (Mens E-Mail, Womens E-Mail, No E-Mail)
  - Outcome Variables: `visit`, `conversion`, `spend`
- **Missing Values:** None.
- **Outcome Distribution:**
  - `visit`: mean = 0.147
  - `conversion`: mean = 0.009
  - `spend`: mean = 1.051

### 1.2 Criteo Uplift v2.1
- **Authoritative Source:** [http://go.criteo.net/criteo-research-uplift-v2.1.csv.gz](http://go.criteo.net/criteo-research-uplift-v2.1.csv.gz)
- **Version/Release:** v2.1
- **License/Usage Restrictions:** Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International
- **Acquisition Method:** Direct download via `curl`. Kept in its raw `.gz` compressed state to preserve immutability and save disk space.
- **Checksum (SHA-256):** `2716e1bf0fd157a93b5bf86924d9088419dfbac2022c6cd90030220634f616dc`
- **Location:** `data/raw/criteo/criteo-research-uplift-v2.1.csv.gz`

**Profile Summary:**
- **Rows:** 13,979,592
- **Columns:** 16 (includes `exposure` and `treatment`)
- **Schema:**
  - Observed Features: `f0` through `f11` (Anonymized)
  - Treatment Variable: `treatment` (0 or 1)
  - Outcome Variables: `visit`, `conversion`
- **Missing Values:** None.
- **Outcome Distribution:**
  - `visit`: mean = 0.047
  - `conversion`: mean = 0.003

## 2. Excluded Datasets

In accordance with explicit instructions, the following datasets were **NOT** acquired or added at this stage:
- MT-LIFT
- X5
- PaySim
- CUVET

## 3. Storage and Provenance Compliance

- **No git commits:** Raw datasets have not been and will not be committed to Git.
- **No data transformation:** Both datasets are strictly preserved in their raw downloaded formats. 
- **Manifest Tracking:** A `dataset_manifest.json` was created in `data/` recording all metadata and checksums.
- **No fabricated meanings:** Criteo anonymized features (`f0`-`f11`) retain their anonymized status, and no payment/business meanings have been assigned to them.
- **Clear Variable Separation:** For both datasets, the profiling scripts and reporting artifacts explicitly distinguish between observed covariates, treatment variables, and outcome variables.
