package com.efiling.service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for real-time automation logging and progress tracking.
 * 
 * This service provides a bridge between the automation service layer
 * and the frontend, enabling real-time status updates and progress tracking.
 */
public interface AutomationLoggingService {

    /**
     * Logs an automation event with timestamp and severity.
     * 
     * @param sessionId Current automation session ID
     * @param message Log message
     * @param level Log level (INFO, WARN, ERROR, SUCCESS)
     * @param progress Optional progress percentage (0-100)
     */
    void logEvent(String sessionId, String message, LogLevel level, Integer progress);

    /**
     * Updates the current automation step.
     * 
     * @param sessionId Current automation session ID
     * @param step Current step description
     * @param progress Optional progress percentage (0-100)
     */
    void updateStep(String sessionId, String step, Integer progress);

    /**
     * Gets all logs for a specific session.
     * 
     * @param sessionId Session ID to retrieve logs for
     * @return List of log entries
     */
    List<AutomationLogEntry> getSessionLogs(String sessionId);

    /**
     * Gets the current status and progress for a session.
     * 
     * @param sessionId Session ID to check
     * @return Current session status
     */
    AutomationSessionStatus getSessionStatus(String sessionId);

    /**
     * Clears logs for a specific session.
     * 
     * @param sessionId Session ID to clear logs for
     */
    void clearSessionLogs(String sessionId);

    /**
     * Sets session as inactive
     *
     * @param sessionId Session ID to set session inactive
     */
    void markSessionInactive(String sessionId);
    /**
     * Log entry for automation events.
     */
    class AutomationLogEntry {
        private final String sessionId;
        private final LocalDateTime timestamp;
        private final String message;
        private final LogLevel level;
        private final Integer progress;

        public AutomationLogEntry(String sessionId, String message, LogLevel level, Integer progress) {
            this.sessionId = sessionId;
            this.timestamp = LocalDateTime.now();
            this.message = message;
            this.level = level;
            this.progress = progress;
        }

        // Getters
        public String getSessionId() { return sessionId; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public String getMessage() { return message; }
        public LogLevel getLevel() { return level; }
        public Integer getProgress() { return progress; }
    }

    /**
     * Current session status.
     */
    class AutomationSessionStatus {
        private final String sessionId;
        private final String currentStep;
        private final int progress;
        private final boolean isActive;
        private final LocalDateTime lastUpdated;

        public AutomationSessionStatus(String sessionId, String currentStep, int progress, boolean isActive) {
            this.sessionId = sessionId;
            this.currentStep = currentStep;
            this.progress = progress;
            this.isActive = isActive;
            this.lastUpdated = LocalDateTime.now();
        }

        // Getters
        public String getSessionId() { return sessionId; }
        public String getCurrentStep() { return currentStep; }
        public int getProgress() { return progress; }
        public boolean isActive() { return isActive; }
        public LocalDateTime getLastUpdated() { return lastUpdated; }
    }

    /**
     * Log levels for automation events.
     */
    enum LogLevel {
        INFO("info"),
        SUCCESS("success"),
        WARN("warning"),
        ERROR("error");

        private final String frontendLevel;

        LogLevel(String frontendLevel) {
            this.frontendLevel = frontendLevel;
        }

        public String getFrontendLevel() {
            return frontendLevel;
        }
    }
}
