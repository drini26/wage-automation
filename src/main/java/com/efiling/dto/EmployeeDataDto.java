package com.efiling.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Data Transfer Object for employee information.
 * 
 * This DTO represents the employee data that will be processed and submitted
 * to the e-filing portal. It includes validation annotations to ensure data integrity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDataDto implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Employee identification number following Albanian ID format
     * Pattern: Letter + 8 digits + Letter (e.g., "A12345678B")
     */
    @NotBlank(message = "Employee ID cannot be blank")
    @Pattern(regexp = "^[A-Za-z]\\d{8}[A-Za-z]$", 
             message = "Employee ID must follow format: Letter + 8 digits + Letter")
    private String employeeId;

    /**
     * Number of days worked by the employee
     */
    @NotNull(message = "Days worked cannot be null")
    @Min(value = 0, message = "Days worked must be non-negative")
    private Integer daysWorked;

    /**
     * Gross wage amount for the employee
     */
    @NotNull(message = "Wage cannot be null")
    @Min(value = 0, message = "Wage must be non-negative")
    private Integer wage;

    /**
     * Employee name (optional, populated from the portal)
     */
    private String employeeName;

    /**
     * Processing status for tracking
     */
    @Builder.Default
    private ProcessingStatus status = ProcessingStatus.PENDING;

    /**
     * Error message if processing failed
     */
    private String errorMessage;

    /**
     * Processing timestamp
     */
    private java.time.LocalDateTime processedAt;

    /**
     * Enumeration for processing status
     */
    public enum ProcessingStatus {
        PENDING,
        PROCESSING,
        SUCCESS,
        FAILED,
        RETRY
    }

    /**
     * Formats the wage amount with proper thousand separators
     * 
     * @return Formatted wage string
     */
    public String getFormattedWage() {
        if (wage == null) {
            return "0";
        }
        return String.format("%,d", wage);
    }

    /**
     * Checks if this employee data is valid for processing
     * 
     * @return true if valid, false otherwise
     */
    public boolean isValidForProcessing() {
        return employeeId != null && !employeeId.trim().isEmpty() &&
               daysWorked != null && daysWorked >= 0 &&
               wage != null && wage >= 0;
    }
}
