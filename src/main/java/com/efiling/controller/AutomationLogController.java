package com.efiling.controller;

import com.efiling.service.AutomationLoggingService;
import com.efiling.service.impl.AutomationLoggingServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for real-time automation logging and status monitoring.
 * 
 * This controller provides endpoints for the frontend to retrieve real-time
 * automation logs and status updates.
 */
@RestController
@RequestMapping("/api/automation/logs")
@RequiredArgsConstructor
@Slf4j
public class AutomationLogController {

    private final AutomationLoggingService loggingService;

    /**
     * Gets all logs for a specific session.
     * 
     * @param sessionId Session ID to retrieve logs for
     * @return List of log entries with timestamps and levels
     */
    @GetMapping("/{sessionId}")
    public ResponseEntity<List<AutomationLoggingService.AutomationLogEntry>> getSessionLogs(
            @PathVariable String sessionId) {
        
        log.debug("Retrieving logs for session: {}", sessionId);
        List<AutomationLoggingService.AutomationLogEntry> logs = loggingService.getSessionLogs(sessionId);
        return ResponseEntity.ok(logs);
    }

    /**
     * Gets the current status and progress for a session.
     * 
     * @param sessionId Session ID to check
     * @return Current session status with progress
     */
    @GetMapping("/{sessionId}/status")
    public ResponseEntity<AutomationLoggingService.AutomationSessionStatus> getSessionStatus(
            @PathVariable String sessionId) {
        
        log.debug("Retrieving status for session: {}", sessionId);
        AutomationLoggingService.AutomationSessionStatus status = loggingService.getSessionStatus(sessionId);
        return ResponseEntity.ok(status);
    }

    /**
     * Gets all active automation sessions.
     * 
     * @return Map of active session IDs to their current status
     */
    @GetMapping("/active")
    public ResponseEntity<Map<String, AutomationLoggingService.AutomationSessionStatus>> getActiveSessions() {
        
        log.debug("Retrieving all active sessions");
        
        // Cast to implementation to access getAllActiveSessions method
        if (loggingService instanceof AutomationLoggingServiceImpl) {
            AutomationLoggingServiceImpl impl = (AutomationLoggingServiceImpl) loggingService;
            Map<String, AutomationLoggingService.AutomationSessionStatus> activeSessions = 
                impl.getAllActiveSessions();
            return ResponseEntity.ok(activeSessions);
        }
        
        return ResponseEntity.ok(Map.of());
    }

    /**
     * Clears logs for a specific session.
     * 
     * @param sessionId Session ID to clear logs for
     * @return Success response
     */
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> clearSessionLogs(@PathVariable String sessionId) {
        
        log.info("Clearing logs for session: {}", sessionId);
        loggingService.clearSessionLogs(sessionId);
        return ResponseEntity.ok().build();
    }

    /**
     * Gets recent logs across all sessions (last 50 entries).
     * 
     * @return Recent log entries from all sessions
     */
    @GetMapping("/recent")
    public ResponseEntity<List<AutomationLoggingService.AutomationLogEntry>> getRecentLogs() {
        
        log.debug("Retrieving recent logs from all sessions");
        
        // This would require additional implementation in the logging service
        // For now, return empty list as placeholder
        return ResponseEntity.ok(List.of());
    }

    /**
     * Gets logs for a session filtered by log level.
     * 
     * @param sessionId Session ID to retrieve logs for
     * @param level Log level to filter by (info, success, warning, error)
     * @return Filtered list of log entries
     */
    @GetMapping("/{sessionId}/filter")
    public ResponseEntity<List<AutomationLoggingService.AutomationLogEntry>> getFilteredLogs(
            @PathVariable String sessionId,
            @RequestParam String level) {
        
        log.debug("Retrieving filtered logs for session: {}, level: {}", sessionId, level);
        
        List<AutomationLoggingService.AutomationLogEntry> allLogs = 
            loggingService.getSessionLogs(sessionId);
        
        AutomationLoggingService.LogLevel logLevel;
        try {
            logLevel = AutomationLoggingService.LogLevel.valueOf(level.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
        
        List<AutomationLoggingService.AutomationLogEntry> filteredLogs = allLogs.stream()
            .filter(log -> log.getLevel() == logLevel)
            .toList();
        
        return ResponseEntity.ok(filteredLogs);
    }
}
