# RevPilot Repository Structure

## 1. Old Structure Summary
The previous repository structure was extremely flat. All canonical specifications, historical audits, research reports, architecture decisions, operational policies, and data processing scripts were co-located in the root directory.

## 2. Problems with Old Structure
- **Cognitive Overload:** 15+ markdown files in the root made it impossible to distinguish core product specifications from historical audits or temporary research.
- **No Implementation Stubs:** There were no directories established for the actual implementation, blurring the lines between documentation and code.
- **Mixed Boundaries:** Python scripts for exploratory data analysis were mixed with core backend architectural specifications.
- **Unclear Status:** It was difficult for a new developer to know where to begin coding or where to find the source of truth for the domain model.

## 3. New Structure
```text
RevPilot/
├── README.md
├── .gitignore
├── backend/                  (Spring Boot Modular Monolith)
│   ├── pom.xml
│   └── src/
├── simulator/                (Python Synthetic Ground Truth)
│   ├── pyproject.toml
│   └── src/
├── evaluation/               (Python Evaluation Engine)
│   ├── pyproject.toml
│   └── src/
├── configs/
├── tests/
├── scripts/                  (EDA and utility scripts)
│   ├── profile_criteo.py
│   ├── profile_hillstrom.py
│   ├── run_eda.py
│   └── scratch_harden.py
└── docs/
    ├── specification/        (Authoritative Product & Domain Definitions)
    ├── architecture/         (System Design & Component Rules)
    ├── decisions/            (Historical Changelogs & Resolutions)
    ├── operations/           (Safety, Failures, Blockers)
    ├── research/             (Data Methodology & Exploration)
    ├── audits/               (Consistency Checks & Hardening)
    └── reports/              (Tech Stack & Structure)
```

## 4. File Movement Mapping

| Original Path | New Path | Reason |
|---------------|----------|--------|
| `PROJECT_SPEC.md` | `docs/specification/` | Canonical product definition. |
| `DOMAIN_MODEL.md` | `docs/specification/` | Canonical entity definition. |
| `SCHEMAS.md` | `docs/specification/` | Canonical interface contracts. |
| `INTERFACES.md` | `docs/specification/` | Canonical API definitions. |
| `DATA_FLOW.md` | `docs/specification/` | Canonical data movement. |
| `GUARDRAILS.md` | `docs/specification/` | Canonical safety rules. |
| `DATA_POLICY.md` | `docs/specification/` | Canonical data provenance. |
| `ASSUMPTIONS.md` | `docs/specification/` | Canonical system assumptions. |
| `EVALUATION_POLICY.md` | `docs/specification/` | Canonical evaluation constraints. |
| `ARCHITECTURE.md` | `docs/architecture/` | Core system design. |
| `ARCHITECTURE_DECISIONS.md` | `docs/architecture/` | Architectural rationale. |
| `COMPONENT_RESPONSIBILITIES.md` | `docs/architecture/` | Module boundaries. |
| `ARCHITECTURE_DIAGRAM.md` | `docs/architecture/` | Visual representation. |
| `DECISIONS.md` | `docs/decisions/` | Historical decisions. |
| `SPEC_RESOLUTION_F001-F011.md` | `docs/decisions/` | Historical resolutions. |
| `SPEC_V1_1_CHANGELOG.md` | `docs/decisions/` | Historical changelog. |
| `FAILURE_POLICY.md` | `docs/operations/` | Operational edge cases. |
| `IMPLEMENTATION_BLOCKERS.md` | `docs/operations/` | Open business blockers. |
| `DEFINITION_OF_DONE.md` | `docs/operations/` | Engineering standards. |
| `AGENTS.md` | `docs/operations/` | Agent operating procedures. |
| `DATA_EXPLORATION_REPORT.md` | `docs/research/` | EDA findings. |
| `DATA_ACQUISITION_REPORT.md` | `docs/research/` | Dataset sourcing. |
| `DATA_PROCESSING_REQUIREMENTS.md` | `docs/research/` | Feature engineering. |
| `docs/data_methodology.md` | `docs/research/` | ML methodology. |
| `docs/methodology.md` | `docs/research/` | General ML methodology. |
| `SPEC_AUDIT.md` | `docs/audits/` | Historical integrity check. |
| `SPEC_HARDENING_AUDIT.md` | `docs/audits/` | Historical integrity check. |
| `ECONOMIC_CONSISTENCY_AUDIT.md` | `docs/audits/` | Historical integrity check. |
| `ARCHITECTURE_AUDIT.md` | `docs/audits/` | Historical integrity check. |
| `DATA_EXPLORATION_AUDIT.md` | `docs/audits/` | Historical integrity check. |
| `docs/evaluation_report.md` | `docs/reports/` | General evaluation report. |
| `docs/limitations.md` | `docs/reports/` | System limitations. |
| `docs/competitive_analysis.md` | `docs/reports/` | Product context. |
| `docs/problem_statement.md` | `docs/reports/` | Product context. |
| `*.py` scripts | `scripts/` | Python data scripts separated from documentation. |

## 5. Architectural Rationale
The repository is now strictly partitioned by its execution boundaries. 
- The `backend/` houses the production-ready modular monolith in Spring Boot. 
- The `simulator/` and `evaluation/` directories strictly isolate the Python-based synthetic ground truth and research pipelines, physically enforcing the separation between the **Production Plane** and the **Evaluation Plane**.

## 6. Implementation Boundaries
- **Where future backend code belongs:** `backend/src/main/java/com/revpilot/`
- **Where future evaluation code belongs:** `evaluation/src/`
- **Where tests belong:** Corresponding `tests/` directories within each module (e.g., `backend/src/test/java`).
- **Where configuration belongs:** `configs/` for global project deployment configurations, and `src/main/resources/` for Spring Boot specific settings.
- **What remains intentionally empty:** The implementation directories are currently hollow skeletons, awaiting the commencement of the actual coding phase.
