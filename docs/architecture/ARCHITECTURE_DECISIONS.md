# RevPilot — Architecture Decisions

Version: 1.1

This document records the core architectural constraints and decisions derived strictly from the specification. 

---

### DEC-A01: Optimizer / Guardrail Separation
**Decision:** The Policy Optimizer and Policy Guardrail Engine are structurally isolated.
**Rationale:** The optimizer handles global allocations over the batch. The guardrails act as a final independent safety check.
**Constraint:** Guardrails MUST NOT re-optimize or substitute actions upon rejection. They may only reject and replace with `Guardrail-enforced NO_ACTION`.

### DEC-A02: Batch Bounded-Window Execution
**Decision:** The MVP architecture uses a discrete batch/bounded-window process, not an unrestricted streaming real-time optimizer.
**Rationale:** Required by the specification to allow portfolio-level optimization over a finite opportunity set.

### DEC-A03: Strict Data Plane Isolation
**Decision:** The architecture is separated into three distinct planes: Research, RevProduction, and Simulation/Evaluation.
**Rationale:** Prevents methodology datasets (Criteo/Hillstrom) from leaking into the production decision path. Ensures the causal simulator remains a synthetic ground-truth engine isolated from the real-time inference pipeline.

### DEC-A04: Relational History Store
**Decision:** The Intervention History Store is defined as a persistent relational data store.
**Rationale:** It serves as the authoritative source for frequency and cooldown constraints, requiring strong consistency across batch windows.

### DEC-A05: NO_ACTION as a First-Class Decision
**Decision:** `NO_ACTION` is treated as a valid candidate action throughout the pipeline.
**Rationale:** The system must explicitly distinguish between `Optimizer-selected NO_ACTION` (due to low/negative expected value), `Guardrail-enforced NO_ACTION` (due to constraint violations), and `Failure-safe NO_ACTION`.

### DEC-A06: No Gateway Routing
**Decision:** Payment gateway routing (Smart Routing) is explicitly excluded from the RevPilot architecture.
**Rationale:** RevPilot is a recovery intervention policy engine, not a payment processor or gateway selection engine.

### DEC-A07: Externalized Configuration
**Decision:** All business policies, constraints, simulator parameters, and evaluation splits are externalized into YAML config files.
**Rationale:** Prevents hardcoding of budgets, capacities, and methodology within the model logic.
