package com.revpilot.intake;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.Map;
import java.util.Collections;

/**
 * Represents a single point in time where a failed or at-risk payment could be subject to a recovery intervention.
 */
public record Opportunity(
        String opportunityId,
        String customerId,
        Instant timestamp,
        BigDecimal eligibleRevenue,
        Map<String, Object> rawFeatures) {

    public Opportunity {
        Objects.requireNonNull(opportunityId, "opportunityId must not be null");
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(timestamp, "timestamp must not be null");
        Objects.requireNonNull(eligibleRevenue, "eligibleRevenue must not be null");
        
        if (eligibleRevenue.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("eligibleRevenue cannot be negative");
        }
        
        rawFeatures = rawFeatures == null ? Collections.emptyMap() : Map.copyOf(rawFeatures);
    }
}
