package com.efiling.exception;

/**
 * Base exception for automation-related errors.
 * 
 * This exception is the parent class for all exceptions that occur
 * during the web automation process, including login failures,
 * navigation issues, and data submission problems.
 */
public class AutomationException extends RuntimeException {

    private final String errorCode;

    public AutomationException(String message) {
        super(message);
        this.errorCode = null;
    }

    public AutomationException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
    }

    public AutomationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public AutomationException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    /**
     * Gets the error code associated with this exception.
     * 
     * @return Error code or null if not set
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Checks if an error code is associated with this exception.
     * 
     * @return true if error code is present
     */
    public boolean hasErrorCode() {
        return errorCode != null && !errorCode.trim().isEmpty();
    }
}
