# Data Directory

This directory is organized by provenance.

raw/
Original downloaded datasets.
Never modify directly.

processed/
Reproducibly transformed datasets.

synthetic/
Generated payment simulation datasets.

metadata/
Dataset provenance and schema information.

---

# Rules

Never commit:

- credentials
- API keys
- payment credentials
- personal data
- production customer data

Every dataset must have metadata.

Every generated dataset must record:

- generator version
- seed
- configuration
- timestamp
