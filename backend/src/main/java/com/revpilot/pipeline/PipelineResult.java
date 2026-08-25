package com.revpilot.pipeline;

import java.util.Objects;
import java.util.Optional;

import com.revpilot.guardrails.GuardrailDecision;

/**
 * Represents the final result of processing an opportunity in the decision pipeline.
 * Explicitly distinguishes between a valid economic/safety decision and an item-level TBD blocker.
 */
public record PipelineResult(
        String opportunityId,
        Optional<GuardrailDecision> decision,
        boolean isItemLevelTbd,
        Optional<String> tbdReason) {

    public PipelineResult {
        Objects.requireNonNull(opportunityId, "opportunityId must not be null");
        Objects.requireNonNull(decision, "decision must not be null");
        Objects.requireNonNull(tbdReason, "tbdReason must not be null");

        if (isItemLevelTbd && decision.isPresent()) {
            throw new IllegalArgumentException("Cannot have a decision if the item is TBD blocked");
        }
        if (!isItemLevelTbd && decision.isEmpty()) {
            throw new IllegalArgumentException("Must have a decision if the item is not TBD blocked");
        }
        if (isItemLevelTbd && tbdReason.isEmpty()) {
            throw new IllegalArgumentException("Must provide a TBD reason if the item is TBD blocked");
        }
    }

    public static PipelineResult resolved(String opportunityId, GuardrailDecision decision) {
        return new PipelineResult(opportunityId, Optional.of(decision), false, Optional.empty());
    }

    public static PipelineResult itemLevelTbd(String opportunityId, String reason) {
        return new PipelineResult(opportunityId, Optional.empty(), true, Optional.of(reason));
    }
}
