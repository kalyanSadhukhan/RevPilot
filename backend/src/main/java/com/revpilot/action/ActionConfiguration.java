package com.revpilot.action;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * Defines explicit costs and priorities for canonical actions, used for tie-breaking and valuation.
 */
public record ActionConfiguration(
        Action action,
        BigDecimal configuredCost,
        int priority,
        boolean isDiscountAction,
        BigDecimal discountAmount) {

    public ActionConfiguration {
        Objects.requireNonNull(action, "action must not be null");
        Objects.requireNonNull(configuredCost, "configuredCost must not be null");
        
        if (isDiscountAction && discountAmount == null) {
            throw new IllegalArgumentException("discountAmount is required for discount actions");
        }
    }
}
