package com.efiling.exception;

import java.util.List;

/**
 * Exception thrown when data validation fails.
 * 
 * This exception contains detailed validation errors that can be
 * presented to the user for correction.
 */
public class ValidationException extends RuntimeException {

    private final List<String> validationErrors;

    public ValidationException(String message) {
        super(message);
        this.validationErrors = List.of();
    }

    public ValidationException(String message, List<String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors != null ? validationErrors : List.of();
    }

    public ValidationException(String message, Throwable cause, List<String> validationErrors) {
        super(message, cause);
        this.validationErrors = validationErrors != null ? validationErrors : List.of();
    }

    /**
     * Gets the list of validation errors.
     * 
     * @return List of validation error messages
     */
    public List<String> getValidationErrors() {
        return validationErrors;
    }

    /**
     * Checks if there are any validation errors.
     * 
     * @return true if there are validation errors
     */
    public boolean hasValidationErrors() {
        return !validationErrors.isEmpty();
    }
}
