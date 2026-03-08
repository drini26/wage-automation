package com.efiling.service.impl;

import com.efiling.service.AutomationLoggingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementation of AutomationLoggingService for real-time automation logging.
 * 
 * This service maintains in-memory logs and status for active automation sessions,
 * providing real-time updates to the frontend via REST endpoints.
 */
@Slf4j
@Service
public class AutomationLoggingServiceImpl implements AutomationLoggingService {

    // Thread-safe storage for session logs and status
    private final Map<String, List<AutomationLogEntry>> sessionLogs = new ConcurrentHashMap<>();
    private final Map<String, AutomationSessionStatus> sessionStatus = new ConcurrentHashMap<>();

    @Override
    public void logEvent(String sessionId, String message, LogLevel level, Integer progress) {
        AutomationLogEntry entry = new AutomationLogEntry(sessionId, message, level, progress);
        
        // Add to session logs
        sessionLogs.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(entry);
        
        // Update session status if progress provided
        if (progress != null) {
            AutomationSessionStatus currentStatus = sessionStatus.get(sessionId);
            String currentStep = currentStatus != null ? currentStatus.getCurrentStep() : "Processing...";
            sessionStatus.put(sessionId, new AutomationSessionStatus(sessionId, currentStep, progress, true));
        }
        
        // Log to application log as well
        log.info("[{}] {}: {}", sessionId, level.name(), message);
    }

    @Override
    public void updateStep(String sessionId, String step, Integer progress) {
        AutomationSessionStatus currentStatus = sessionStatus.get(sessionId);
        int currentProgress = progress != null ? progress : (currentStatus != null ? currentStatus.getProgress() : 0);
        
        sessionStatus.put(sessionId, new AutomationSessionStatus(sessionId, step, currentProgress, true));
        
        // Also log the step change
        logEvent(sessionId, step, LogLevel.INFO, progress);
    }

    @Override
    public List<AutomationLogEntry> getSessionLogs(String sessionId) {
        return sessionLogs.getOrDefault(sessionId, new ArrayList<>());
    }

    @Override
    public AutomationSessionStatus getSessionStatus(String sessionId) {
        return sessionStatus.getOrDefault(sessionId, 
            new AutomationSessionStatus(sessionId, "Not started", 0, false));
    }

    @Override
    public void clearSessionLogs(String sessionId) {
        sessionLogs.remove(sessionId);
        sessionStatus.remove(sessionId);
        log.info("Cleared logs for session: {}", sessionId);
    }

    /**
     * Gets all active sessions.
     * 
     * @return Map of session IDs to their current status
     */
    public Map<String, AutomationSessionStatus> getAllActiveSessions() {
        Map<String, AutomationSessionStatus> activeSessions = new HashMap<>();
        sessionStatus.entrySet().stream()
            .filter(entry -> entry.getValue().isActive())
            .forEach(entry -> activeSessions.put(entry.getKey(), entry.getValue()));
        return activeSessions;
    }

    /**
     * Marks a session as inactive (completed/failed).
     * 
     * @param sessionId Session ID to mark as inactive
     */
    public void markSessionInactive(String sessionId) {
        AutomationSessionStatus currentStatus = sessionStatus.get(sessionId);
        if (currentStatus != null) {
            sessionStatus.put(sessionId, new AutomationSessionStatus(
                sessionId, 
                currentStatus.getCurrentStep(), 
                currentStatus.getProgress(), 
                false
            ));
        }
    }

    /**
     * Cleans up old sessions (older than 24 hours).
     */
    public void cleanupOldSessions() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        
        sessionLogs.entrySet().removeIf(entry -> {
            if (entry.getValue().isEmpty()) return true;
            LocalDateTime lastLogTime = entry.getValue().get(entry.getValue().size() - 1).getTimestamp();
            return lastLogTime.isBefore(cutoff);
        });
        
        sessionStatus.entrySet().removeIf(entry -> 
            entry.getValue().getLastUpdated().isBefore(cutoff));
        
        log.debug("Cleaned up old automation sessions");
    }
}
