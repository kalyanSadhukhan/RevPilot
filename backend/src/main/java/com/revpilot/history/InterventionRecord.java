package com.revpilot.history;

import com.revpilot.action.Action;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * The persistent history linking the opportunity, execution, and outcome.
 * Authoritative for guardrail cooldown/frequency checks.
 */
public record InterventionRecord(
        String customerId,
        String opportunityId,
        Action actionExecuted,
        Instant timestamp,
        BigDecimal finalRevenueRecovered) {

    public InterventionRecord {
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(opportunityId, "opportunityId must not be null");
        Objects.requireNonNull(actionExecuted, "actionExecuted must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
    }
}
