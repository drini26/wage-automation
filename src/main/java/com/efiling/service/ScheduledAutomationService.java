package com.efiling.service;

import com.efiling.dto.ProcessingResultDto;

/**
 * Service interface for scheduled automation operations.
 * 
 * This service handles automated scheduling of wage report submissions,
 * including retry logic for failed submissions and batch processing.
 */
public interface ScheduledAutomationService {

    /**
     * Executes the scheduled automation process.
     * 
     * This method is called by the Spring scheduler based on the configured cron expression.
     * It processes all pending files in the input directory and handles retries for failed submissions.
     */
    void executeScheduledAutomation();

    /**
     * Processes a specific file as part of scheduled automation.
     * 
     * @param filePath Path to the file to process
     * @param targetMonth Target month for wage submission
     * @return Processing result
     */
    ProcessingResultDto processScheduledFile(String filePath, String targetMonth);

    /**
     * Handles retry logic for failed submissions.
     * 
     * @param sessionId Session ID to retry
     * @return Processing result of retry attempt
     */
    ProcessingResultDto retryFailedSubmissions(String sessionId);

    /**
     * Gets the status of scheduled automation.
     * 
     * @return Status information
     */
    ScheduledAutomationStatus getScheduledAutomationStatus();

    /**
     * Enables or disables scheduled automation.
     * 
     * @param enabled Whether to enable scheduling
     */
    void setScheduledAutomationEnabled(boolean enabled);

    /**
     * Enumeration for scheduled automation status
     */
    enum ScheduledAutomationStatus {
        ENABLED,
        DISABLED,
        RUNNING,
        ERROR
    }
}
