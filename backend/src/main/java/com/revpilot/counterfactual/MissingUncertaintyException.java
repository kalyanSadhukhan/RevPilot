package com.revpilot.counterfactual;

/**
 * Exception marking the explicit TBD blocker for missing uncertainty representation.
 * It is thrown when uplift bounds cannot be retrieved or provided by the provider.
 */
public class MissingUncertaintyException extends RuntimeException {
    
    public MissingUncertaintyException(String message) {
        super(message);
    }
}
