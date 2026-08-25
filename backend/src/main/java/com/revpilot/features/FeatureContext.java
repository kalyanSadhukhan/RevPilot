package com.revpilot.features;

import com.revpilot.eligibility.CandidateAction;
import com.revpilot.intake.Opportunity;

import java.util.Map;
import java.util.Objects;

/**
 * Encapsulates the assembled features required by the Counterfactual Engine for a specific Opportunity + Action pair.
 */
public record FeatureContext(
        Opportunity opportunity,
        CandidateAction candidateAction,
        Map<String, Object> features) {
        
    public FeatureContext {
        Objects.requireNonNull(opportunity, "opportunity must not be null");
        Objects.requireNonNull(candidateAction, "candidateAction must not be null");
        Objects.requireNonNull(features, "features must not be null");
        features = Map.copyOf(features);
    }
}
