package com.revpilot.history;

import java.util.List;

/**
 * Interface representing access to the Intervention History Store.
 */
public interface InterventionHistory {
    
    /**
     * Retrieves all past interventions for a given customer.
     * Throws exception if DB is unavailable, which becomes a Component failure.
     */
    List<InterventionRecord> getHistoryForCustomer(String customerId);
}
