package com.efiling.service.impl;

import com.efiling.config.EfilingProperties;
import com.efiling.dto.EmployeeDataDto;
import com.efiling.dto.ProcessingResultDto;
import com.efiling.exception.AutomationException;
import com.efiling.exception.ExcelProcessingException;
import com.efiling.exception.ValidationException;
import com.efiling.service.ExcelProcessingService;
import com.efiling.service.ScheduledAutomationService;
import com.efiling.service.SeleniumAutomationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Implementation of ScheduledAutomationService.
 * 
 * This service handles the automated scheduling of wage report submissions,
 * including file discovery, batch processing, and retry logic for failed submissions.
 * 
 * The service integrates with Spring's scheduling framework to provide
 * configurable cron-based execution.
 */
@Slf4j
@Service
public class ScheduledAutomationServiceImpl implements ScheduledAutomationService {

    private final EfilingProperties properties;
    private final ExcelProcessingService excelProcessingService;
    private final SeleniumAutomationService seleniumAutomationService;

    // Track scheduled automation state
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    private final ConcurrentHashMap<String, ProcessingResultDto> recentResults = new ConcurrentHashMap<>();
    private volatile boolean enabled = true;

    @Autowired
    public ScheduledAutomationServiceImpl(EfilingProperties properties,
                                       ExcelProcessingService excelProcessingService,
                                       SeleniumAutomationService seleniumAutomationService) {
        this.properties = properties;
        this.excelProcessingService = excelProcessingService;
        this.seleniumAutomationService = seleniumAutomationService;
        
        // Initialize directories
        initializeDirectories();
    }

    /**
     * Main scheduled method that executes based on the configured cron expression.
     * 
     * This method is automatically called by Spring's task scheduler.
     */
    @Scheduled(cron = "#{@efilingProperties.schedule.cron}")
    public void executeScheduledAutomation() {
        if (!properties.getSchedule().isEnabled() || !enabled) {
            log.debug("Scheduled automation is disabled. Skipping execution.");
            return;
        }

        if (isRunning.compareAndSet(false, true)) {
            try {
                log.info("Starting scheduled automation execution at {}", LocalDateTime.now());
                
                // Process all files in input directory
                List<String> filesToProcess = discoverInputFiles();
                
                if (filesToProcess.isEmpty()) {
                    log.info("No files found for processing");
                    return;
                }

                log.info("Found {} files to process", filesToProcess.size());
                
                // Determine target month (current month by default)
                String targetMonth = getCurrentMonth();
                
                // Process each file
                for (String filePath : filesToProcess) {
                    try {
                        ProcessingResultDto result = processScheduledFile(filePath, targetMonth);
                        recentResults.put(result.getSessionId(), result);
                        
                        // Move processed file to processed directory
                        moveToProcessedDirectory(filePath);
                        
                        log.info("Successfully processed file: {} (Session: {})", 
                                filePath, result.getSessionId());
                        
                    } catch (Exception e) {
                        log.error("Failed to process file: {}", filePath, e);
                    }
                }

                // Handle retry logic if enabled
                if (properties.getSchedule().isAutoRetryFailed()) {
                    handleRetryLogic();
                }

                log.info("Scheduled automation execution completed at {}", LocalDateTime.now());

            } catch (Exception e) {
                log.error("Scheduled automation execution failed", e);
            } finally {
                isRunning.set(false);
            }
        } else {
            log.warn("Scheduled automation is already running. Skipping this execution.");
        }
    }

    @Override
    public ProcessingResultDto processScheduledFile(String filePath, String targetMonth) {
        log.info("Processing scheduled file: {} for month: {}", filePath, targetMonth);

        try {
            // Read and validate Excel file
            List<EmployeeDataDto> employees = excelProcessingService.readAndValidateExcelFile(filePath);
            
            // Process employees using automation service
            ProcessingResultDto result = seleniumAutomationService.processEmployees(employees, targetMonth);
            
            log.info("Scheduled processing completed. Session: {}, Success: {}, Failed: {}", 
                    result.getSessionId(), result.getSuccessfulCount(), result.getFailedCount());

            return result;

        } catch (ValidationException e) {
            log.warn("Validation failed for scheduled file {}: {}", filePath, e.getMessage());
            throw new RuntimeException("Validation failed: " + e.getMessage(), e);

        } catch (ExcelProcessingException e) {
            log.error("Excel processing failed for scheduled file: {}", filePath, e);
            throw new RuntimeException("Excel processing failed: " + e.getMessage(), e);

        } catch (AutomationException e) {
            log.error("Automation failed for scheduled file: {}", filePath, e);
            throw new RuntimeException("Automation failed: " + e.getMessage(), e);
        }
    }

    @Override
    public ProcessingResultDto retryFailedSubmissions(String sessionId) {
        log.info("Retrying failed submissions for session: {}", sessionId);

        ProcessingResultDto originalResult = recentResults.get(sessionId);
        if (originalResult == null) {
            throw new IllegalArgumentException("No result found for session: " + sessionId);
        }

        if (!originalResult.hasFailures()) {
            log.info("No failures to retry for session: {}", sessionId);
            return originalResult;
        }

        try {
            // Retry only failed employees
            ProcessingResultDto retryResult = seleniumAutomationService.processEmployees(
                    originalResult.getFailedEmployees(), 
                    originalResult.getProcessingMonth());

            // Merge results
            ProcessingResultDto mergedResult = mergeResults(originalResult, retryResult);
            recentResults.put(sessionId, mergedResult);

            log.info("Retry completed for session: {}. Additional success: {}, Remaining failures: {}", 
                    sessionId, retryResult.getSuccessfulCount(), mergedResult.getFailedCount());

            return mergedResult;

        } catch (Exception e) {
            log.error("Retry failed for session: {}", sessionId, e);
            throw new RuntimeException("Retry failed: " + e.getMessage(), e);
        }
    }

    @Override
    public ScheduledAutomationStatus getScheduledAutomationStatus() {
        if (!enabled) {
            return ScheduledAutomationStatus.DISABLED;
        }
        if (isRunning.get()) {
            return ScheduledAutomationStatus.RUNNING;
        }
        return ScheduledAutomationStatus.ENABLED;
    }

    @Override
    public void setScheduledAutomationEnabled(boolean enabled) {
        this.enabled = enabled;
        log.info("Scheduled automation {}", enabled ? "enabled" : "disabled");
    }

    /**
     * Discovers Excel files in the input directory.
     */
    private List<String> discoverInputFiles() {
        List<String> files = new ArrayList<>();
        Path inputPath = Paths.get(properties.getFile().getInputDirectory());

        if (!Files.exists(inputPath)) {
            log.warn("Input directory does not exist: {}", inputPath);
            return files;
        }

        try {
            File inputDir = inputPath.toFile();
            File[] fileList = inputDir.listFiles((dir, name) -> {
                String lowerName = name.toLowerCase();
                for (String extension : properties.getFile().getSupportedExtensions()) {
                    if (lowerName.endsWith(extension.toLowerCase())) {
                        return true;
                    }
                }
                return false;
            });

            if (fileList != null) {
                for (File file : fileList) {
                    files.add(file.getAbsolutePath());
                }
            }

        } catch (Exception e) {
            log.error("Error discovering input files", e);
        }

        return files;
    }

    /**
     * Gets the current month in the expected format.
     */
    private String getCurrentMonth() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"));
    }

    /**
     * Moves processed file to the processed directory.
     */
    private void moveToProcessedDirectory(String filePath) {
        try {
            Path source = Paths.get(filePath);
            Path processedDir = Paths.get(properties.getFile().getProcessedDirectory());
            
            if (!Files.exists(processedDir)) {
                Files.createDirectories(processedDir);
            }

            String fileName = source.getFileName().toString();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String newFileName = timestamp + "_" + fileName;
            
            Path destination = processedDir.resolve(newFileName);
            Files.move(source, destination);
            
            log.debug("Moved processed file to: {}", destination);

        } catch (Exception e) {
            log.warn("Failed to move processed file: {}", filePath, e);
        }
    }

    /**
     * Handles retry logic for failed submissions.
     */
    private void handleRetryLogic() {
        log.debug("Handling retry logic for failed submissions");

        int maxRetries = properties.getSchedule().getMaxRetryAttempts();
        
        for (ProcessingResultDto result : recentResults.values()) {
            if (result.hasFailures() && shouldRetry(result, maxRetries)) {
                try {
                    log.info("Auto-retrying failed submissions for session: {}", result.getSessionId());
                    retryFailedSubmissions(result.getSessionId());
                    
                    // Wait between retries
                    Thread.sleep(properties.getSchedule().getRetryDelay().toMillis());
                    
                } catch (Exception e) {
                    log.error("Auto-retry failed for session: {}", result.getSessionId(), e);
                }
            }
        }
    }

    /**
     * Determines if a result should be retried based on retry count and timing.
     */
    private boolean shouldRetry(ProcessingResultDto result, int maxRetries) {
        // Simple implementation - in production, you might want to track retry count per session
        return result.getFailedCount() > 0 && 
               result.getEndTime() != null &&
               result.getEndTime().plusHours(1).isAfter(LocalDateTime.now());
    }

    /**
     * Merges original result with retry result.
     */
    private ProcessingResultDto mergeResults(ProcessingResultDto original, ProcessingResultDto retry) {
        List<EmployeeDataDto> mergedSuccessful = new ArrayList<>(original.getSuccessfulEmployees());
        mergedSuccessful.addAll(retry.getSuccessfulEmployees());

        List<EmployeeDataDto> mergedFailed = new ArrayList<>();
        for (EmployeeDataDto failed : original.getFailedEmployees()) {
            if (!retry.getSuccessfulEmployees().stream()
                    .anyMatch(e -> e.getEmployeeId().equals(failed.getEmployeeId()))) {
                mergedFailed.add(failed);
            }
        }

        return ProcessingResultDto.builder()
                .sessionId(original.getSessionId())
                .processingMonth(original.getProcessingMonth())
                .startTime(original.getStartTime())
                .endTime(LocalDateTime.now())
                .totalEmployees(original.getTotalEmployees())
                .successfulCount(mergedSuccessful.size())
                .failedCount(mergedFailed.size())
                .successfulEmployees(mergedSuccessful)
                .failedEmployees(mergedFailed)
                .status(mergedFailed.isEmpty() ? 
                        ProcessingResultDto.ProcessingStatus.COMPLETED : 
                        ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS)
                .build();
    }

    /**
     * Initializes required directories.
     */
    private void initializeDirectories() {
        try {
            String[] directories = {
                    properties.getFile().getInputDirectory(),
                    properties.getFile().getOutputDirectory(),
                    properties.getFile().getProcessedDirectory()
            };

            for (String dir : directories) {
                Path path = Paths.get(dir);
                if (!Files.exists(path)) {
                    Files.createDirectories(path);
                    log.info("Created directory: {}", dir);
                }
            }

        } catch (Exception e) {
            log.error("Failed to initialize directories", e);
        }
    }
}
