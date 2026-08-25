# RevPilot Technology Stack

## 1. Recommendation

**Recommended Stack:**
- **Production Backend:** Java 21 + Spring Boot (Modular Monolith)
- **Database:** PostgreSQL (Spring Data JPA)
- **Model Inference:** Local Java adapter / abstraction (FastAPI is a future option)
- **Research / Simulation / Evaluation:** Python (NumPy, Pandas, scikit-learn)
- **Frontend:** None for the MVP (Focus is entirely on the decision engine API)
- **Containerization:** Docker (Single container for backend MVP)

## 2. Why This Stack

RevPilot is primarily a complex policy and decision-engine backend, rather than a pure machine-learning pipeline. The system requires strict validation, robust transactional boundaries, orchestration of multiple distinct engines (Eligibility, Valuation, Optimizer, Guardrails), and an immutable audit trail (Intervention History). 

Spring Boot excels at building enterprise-grade, deeply validated, and transactionally secure orchestrators. Conversely, Python is universally required for the causal uplift modeling, synthetic data simulation, and evaluation components. By isolating the data science and inference execution in Python, the production backend can leverage Java's strict typing and OOP for the business logic.

## 3. Spring Boot Suitability

**Score: 9/10**

Spring Boot is an exceptionally strong fit for the RevPilot production decision engine:
- **REST API:** Spring Web provides robust, production-ready routing.
- **Domain Modeling:** Java's strict OOP is perfect for RevPilot’s linear, heavily constrained domain entities (`ExpectedNetValue`, `Opportunity`, `OptimizationDecision`).
- **Optimization:** Deterministic, rules-based logic and tie-breaking is easily implemented in pure Java.
- **Persistence:** Spring Data JPA effortlessly handles relational persistence for `Opportunity` and `InterventionRecord`.
- **Configuration:** Hierarchical YAML configurations cleanly handle guardrail and policy parameters.
- **Testing:** JUnit, Mockito, and Testcontainers allow for exhaustive testing of safety constraints.
- **Observability:** Actuator and Micrometer provide immediate health checks and metrics out-of-the-box.
- **Buildathon Suitability:** High. Spring Initializr and rapid scaffolding enable very fast MVP delivery of complex business logic.

## 4. Spring Boot Limitations

- **ML Ecosystem:** Java's machine learning ecosystem is severely limited compared to Python. Training causal uplift models natively in Java is impractical.
- **Numerical Experimentation:** Python is vastly superior for the synthetic data generation and statistical evaluation required by the Simulator and Evaluation Engine.
- **Complexity:** Spring Boot introduces more boilerplate than FastAPI or Node.js. 

## 5. Backend Comparison

| Technology | Score | Strengths | Weaknesses | Verdict |
|------------|-------|-----------|------------|---------|
| **Spring Boot (Java)** | **9/10** | Unmatched for complex domain modeling, transaction management, OOP, and strict validation. | Verbose; requires a local adapter or interface for ML inference integration. | **Recommended for Core Backend** |
| **FastAPI (Python)** | **7/10** | Unified language for ML and backend; very fast to prototype. | Weak OOP structure for complex domain rules; SQLAlchemy is less robust than JPA for complex graphs. | Excellent future option for independent model inference service, but rejected for MVP backend. |
| **Node.js/TypeScript**| **5/10** | Great for I/O bound tasks and frontend sharing. | Lacks numerical/ML ecosystem entirely; weak transaction orchestration compared to Spring. | **Rejected** |

## 6. Recommended Language Split

- **Production Backend:** Java (Spring Boot)
- **Model Training:** Python
- **Model Inference:** Java (Local abstraction/adapter calling out to Python if needed, or embedded models)
- **Simulation:** Python
- **Evaluation:** Python
- **Frontend:** N/A for MVP

## 7. Database

**PostgreSQL**
Reasoning: RevPilot requires strict relational integrity for the Intervention History Store to enforce customer frequency guardrails. PostgreSQL is the industry standard for ACID-compliant, reliable relational data, perfectly supported by Spring Data JPA.

## 8. Infrastructure

- **Docker:** For reproducible builds and deployment of the Spring Boot Modular Monolith.
- **PostgreSQL Database:** Primary relational store.

## 9. What NOT To Use

The following are explicitly **excluded** to avoid overengineering the MVP:
- **FastAPI / Separate Inference Service:** Do NOT create a FastAPI service yet. A local adapter/interface behind a Counterfactual Engine abstraction is preferred over a network hop to Python, unless there is an actual deployment/runtime requirement for separation. FastAPI is an excellent future option.
- **Kafka / Message Brokers:** The Bounded Decision Window can be processed synchronously via a REST payload or simple cron job.
- **Redis:** No distributed caching is required for the MVP.
- **Kubernetes / Service Mesh:** A simple `docker-compose` is sufficient.
- **Microservices (for the core backend):** The entire policy engine (Eligibility, Valuation, Optimizer, Guardrails) should be a Modular Monolith in Spring Boot. Splitting them into microservices would introduce distributed transaction and latency nightmares.
- **Airflow:** Unnecessary for the MVP's simple batch triggers.

## 10. Evolution Path

The Spring Boot backend will be designed as a **Modular Monolith**. Packages will be strictly segregated by domain (`opportunity`, `eligibility`, `economics`, `optimizer`, `guardrail`). If RevPilot scales to the point where the `GuardrailEngine` or `PolicyOptimizer` requires independent scaling or distinct deployments, these well-defined Java packages can easily be extracted into standalone Spring Boot microservices later.
