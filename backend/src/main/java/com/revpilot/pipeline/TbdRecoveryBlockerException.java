package com.revpilot.pipeline;

/**
 * Explicit exception marking an unresolved TBD blocker for a batch-level or component-level failure,
 * preserving the canonical pipeline recovery semantics failure policy.
 */
public class TbdRecoveryBlockerException extends RuntimeException {
    
    public TbdRecoveryBlockerException(String message) {
        super(message);
    }

    public TbdRecoveryBlockerException(String message, Throwable cause) {
        super(message, cause);
    }
}
