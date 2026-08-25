```mermaid
flowchart TD
    subgraph ResearchPlane [Research / Methodology Plane]
        direction TB
        Criteo[(Criteo Uplift v2.1)]
        Hillstrom[(Hillstrom MineThatData)]
        Exp[Model Experimentation & Validation]
        Criteo -.-> Exp
        Hillstrom -.-> Exp
        note1[Methodological datasets only.\nNOT production dependencies.]
    end

    subgraph SimulationPlane [Simulation / Evaluation Plane]
        direction TB
        Sim[Causal Simulator]
        PO[Hidden Potential Outcomes]
        Synth[Synthetic Opportunities]
        Baselines[Baselines B0-B4 & Oracle]
        Eval[Evaluation Engine]
        
        Sim --> PO
        Sim --> Synth
        PO --> Eval
        Baselines --> Eval
    end

    subgraph ProductionPlane [RevProduction Decision Plane]
        direction TB
        OI[Opportunity Intake]
        EE[Eligibility Engine]
        FC[Feature / Context Preparation]
        UE[Counterfactual / Uplift Engine]
        EV[Economic Valuation]
        
        subgraph BDW [Bounded Decision Window]
            POpt[Policy Optimizer]
        end
        
        PGE[Policy Guardrail Engine]
        Exec[Execution Layer]
        OE[Outcome Engine]
        IHS[(Intervention History Store)]
        
        OI --> EE
        EE --> FC
        FC --> UE
        UE --> EV
        EV --> POpt
        POpt --> PGE
        PGE --> Exec
        Exec --> OE
        OE --> IHS
        IHS -.-> EE
        IHS -.-> PGE
        
        note2[Optimizer allocates across batch.\nGuardrail rejects without re-optimization.]
    end

    Synth ==> OI
    OE ==> Eval
```
