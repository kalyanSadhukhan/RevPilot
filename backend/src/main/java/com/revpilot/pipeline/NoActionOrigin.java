package com.revpilot.pipeline;

/**
 * Distinguishes the canonical origins of a NO_ACTION decision.
 */
public enum NoActionOrigin {
    /** Economic decision (e.g., ExpectedNetValue <= 0) */
    OPTIMIZER_SELECTED,
    
    /** Safety/constraint rejection by guardrails */
    GUARDRAIL_ENFORCED,
    
    /** Component/item failure fallback */
    FAILURE_SAFE
}
