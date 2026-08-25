package com.revpilot.intake;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * A finite collection of opportunities gathered over a defined time interval to be optimized jointly.
 */
public record OpportunityBatch(
        String batchId,
        List<Opportunity> opportunities,
        Instant windowStart,
        Instant windowEnd) {

    public OpportunityBatch {
        Objects.requireNonNull(batchId, "batchId must not be null");
        Objects.requireNonNull(opportunities, "opportunities must not be null");
        Objects.requireNonNull(windowStart, "windowStart must not be null");
        Objects.requireNonNull(windowEnd, "windowEnd must not be null");
        
        opportunities = List.copyOf(opportunities);
    }
}
