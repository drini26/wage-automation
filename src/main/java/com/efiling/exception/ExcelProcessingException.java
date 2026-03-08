package com.efiling.exception;

/**
 * Exception thrown when Excel file processing fails.
 * 
 * This exception is used for errors related to reading, parsing,
 * or processing Excel files containing employee data.
 */
public class ExcelProcessingException extends RuntimeException {

    public ExcelProcessingException(String message) {
        super(message);
    }

    public ExcelProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

    public ExcelProcessingException(Throwable cause) {
        super(cause);
    }
}
