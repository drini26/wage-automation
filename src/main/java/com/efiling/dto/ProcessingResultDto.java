package com.efiling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Data Transfer Object for processing results.
 * 
 * This DTO encapsulates the results of an e-filing automation session,
 * including successful and failed employee submissions, along with metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessingResultDto {

    /**
     * Unique identifier for this processing session
     */
    private String sessionId;

    /**
     * The month/year for which wage reports were submitted
     */
    private String processingMonth;

    /**
     * Timestamp when processing started
     */
    private LocalDateTime startTime;

    /**
     * Timestamp when processing completed
     */
    private LocalDateTime endTime;

    /**
     * Total number of employees processed
     */
    private int totalEmployees;

    /**
     * Number of successfully processed employees
     */
    private int successfulCount;

    /**
     * Number of failed employee submissions
     */
    private int failedCount;

    /**
     * List of successfully processed employees
     */
    private List<EmployeeDataDto> successfulEmployees;

    /**
     * List of failed employee submissions with error details
     */
    private List<EmployeeDataDto> failedEmployees;

    /**
     * Overall processing status
     */
    private ProcessingStatus status;

    /**
     * Summary message describing the processing outcome
     */
    private String summaryMessage;

    /**
     * Processing duration in milliseconds
     */
    private long durationMs;

    /**
     * Enumeration for overall processing status
     */
    public enum ProcessingStatus {
        COMPLETED,
        COMPLETED_WITH_ERRORS,
        FAILED,
        CANCELLED,
        PARTIAL_SUCCESS
    }

    /**
     * Calculates the success rate as a percentage
     * 
     * @return Success rate between 0.0 and 100.0
     */
    public double getSuccessRate() {
        if (totalEmployees == 0) {
            return 0.0;
        }
        return (double) successfulCount / totalEmployees * 100.0;
    }

    /**
     * Determines if the processing had any failures
     * 
     * @return true if there were any failed submissions
     */
    public boolean hasFailures() {
        return failedCount > 0;
    }

    /**
     * Updates the end time and calculates duration
     */
    public void finalizeProcessing() {
        this.endTime = LocalDateTime.now();
        if (startTime != null) {
            this.durationMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }

    /**
     * Generates a human-readable summary message
     * 
     * @return Summary message string
     */
    public String generateSummaryMessage() {
        if (summaryMessage != null && !summaryMessage.trim().isEmpty()) {
            return summaryMessage;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Processing completed for ").append(processingMonth);
        sb.append(": ").append(successfulCount).append("/").append(totalEmployees);
        sb.append(" employees processed successfully");

        if (failedCount > 0) {
            sb.append(", ").append(failedCount).append(" failed");
        }

        sb.append(" (Success rate: ").append(String.format("%.1f%%", getSuccessRate())).append(")");

        return sb.toString();
    }
}
