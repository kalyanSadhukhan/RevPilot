package com.revpilot.features;

import com.revpilot.eligibility.CandidateAction;
import com.revpilot.intake.Opportunity;

import java.util.HashMap;

/**
 * Assembles features.
 */
public class FeaturePipeline {
    
    public FeatureContext buildContext(Opportunity opportunity, CandidateAction candidateAction) {
        // Just passes raw features through for MVP slice
        return new FeatureContext(opportunity, candidateAction, new HashMap<>(opportunity.rawFeatures()));
    }
}
