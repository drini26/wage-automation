package com.efiling.controller;

import com.efiling.automation.SeleniumWebDriverService;
import com.efiling.config.EfilingProperties;
import com.efiling.dto.EmployeeDataDto;
import com.efiling.dto.ProcessingResultDto;
import com.efiling.exception.ExcelProcessingException;
import com.efiling.exception.ValidationException;
import com.efiling.service.AutomationLoggingService;
import com.efiling.service.ExcelProcessingService;
import com.efiling.service.SeleniumAutomationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller for E-Filing Automation operations.
 * 
 * This controller provides the main endpoints for the e-filing automation frontend:
 * - Start/stop automation processes
 * - Monitor automation status and progress
 * - Manage system configuration
 * - Shutdown automation sessions
 */
@Slf4j
@RestController
@RequestMapping("/automation")
@Validated
@RequiredArgsConstructor
@CrossOrigin(
    origins = {"http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:3001", "http://127.0.0.1:3001"},
    maxAge = 3600,
    allowCredentials = "true"
)
public class EfilingAutomationController {

    private final ExcelProcessingService excelProcessingService;
    private final SeleniumAutomationService seleniumAutomationService;
    private final SeleniumWebDriverService webDriverService;
    private final EfilingProperties efilingProperties;
    private final AutomationLoggingService loggingService;
    
    // In-memory status tracking for real-time monitoring
    private volatile String automationStatus = "idle";
    private volatile int automationProgress = 0;
    private volatile String currentStep = "Ready to start";
    private volatile String automationError = null;
    private volatile long automationStartTime = 0;
    private volatile List<Map<String, Object>> automationLogs = new ArrayList<>();
    
    /**
     * Add a log entry with timestamp
     */
    private void addLog(String message, String type) {
        Map<String, Object> logEntry = Map.of(
            "timestamp", System.currentTimeMillis(),
            "message", message,
            "type", type
        );
        automationLogs.add(logEntry);
    }
    
    /**
     * Thread-safe setter for currentStep
     */
    private synchronized void setCurrentStep(String step) {
        this.currentStep = step;
    }
    
    /**
     * Thread-safe setter for automationProgress
     */
    private synchronized void setAutomationProgress(int progress) {
        this.automationProgress = progress;
    }
    
    /**
     * Thread-safe setter for automationStatus
     */
    private synchronized void setAutomationStatus(String status) {
        this.automationStatus = status;
    }
    
    /**
     * Thread-safe setter for automationError
     */
    private synchronized void setAutomationError(String error) {
        this.automationError = error;
    }


    /**
     * Shuts down the current automation session.
     * 
     * @return Shutdown confirmation
     */
    @PostMapping("/shutdown")
    public ResponseEntity<ApiResponse<String>> shutdownSession() {
        log.info("Received shutdown request");

        try {
            seleniumAutomationService.shutdown();
            
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Automation session shut down successfully")
                    .build());

        } catch (Exception e) {
            log.error("Failed to shutdown session", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.<String>builder()
                            .success(false)
                            .message("Failed to shutdown session: " + e.getMessage())
                            .build());
        }
    }


    /**
     * Starts the e-filing automation process with the provided configuration.
     * Frontend-compatible endpoint that accepts multipart form data.
     */
    @PostMapping("/automate")
    public ResponseEntity<Map<String, Object>> startAutomation(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("targetMonth") String targetMonth,
            @RequestParam("browserType") String browserType,
            @RequestParam("headless") boolean headless,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "employees", required = false) List<EmployeeDataDto> employees) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            log.info("Starting automation from frontend with browser: {}", browserType);
            
            // Reset status
            automationStatus = "running";
            automationProgress = 5;
            currentStep = "Initializing automation...";
            automationError = null;
            automationStartTime = System.currentTimeMillis();
            
            // Update configuration
            efilingProperties.setUsername(username);
            efilingProperties.setPassword(password);
            efilingProperties.getWebdriver().setBrowserType(browserType);
            efilingProperties.getWebdriver().setHeadless(headless);
            
            // Process file if provided
            List<EmployeeDataDto> employeeList = new ArrayList<>();
            if (file != null && !file.isEmpty()) {
                log.info("Processing uploaded file: {}", file.getOriginalFilename());
                currentStep = "Processing uploaded file...";
                automationProgress = 15;
                
                // Parse employee data from Excel file
                employeeList = parseExcelFile(file);
                
                currentStep = "File parsed successfully";
                automationProgress = 20;
                addLog("Excel file parsed: " + employeeList.size() + " employees found", "success");
            } else if (employees != null) {
                employeeList = employees;
            }
            
            final List<EmployeeDataDto> finalEmployeeList = employeeList;
            
            // Start automation in a separate thread to avoid blocking
            CompletableFuture.runAsync(() -> {
                try {
                    ProcessingResultDto result = seleniumAutomationService.processEmployees(finalEmployeeList, targetMonth);
                    
                    // Update final status based on result
                    if (result.getStatus() == ProcessingResultDto.ProcessingStatus.COMPLETED) {
                        setAutomationStatus("completed");
                        setAutomationProgress(100);
                        setCurrentStep("Automation completed successfully!");
                        addLog("Automation completed successfully!", "success");
                    } else if (result.getStatus() == ProcessingResultDto.ProcessingStatus.FAILED) {
                        setAutomationStatus("error");
                        setAutomationError("Automation failed during processing");
                        setCurrentStep("Automation failed");
                        addLog("Automation failed: " + automationError, "error");
                    } else {
                        setAutomationStatus("completed");
                        setAutomationProgress(100);
                        setCurrentStep("Automation completed with some errors");
                        addLog("Automation completed with some errors", "warning");
                    }
                    
                    log.info("E-filing automation completed with status: {}", automationStatus);
                    
                } catch (Exception driverException) {
                    log.error("E-filing automation failed: {}", driverException.getMessage());
                    setAutomationStatus("error");
                    setAutomationError(driverException.getMessage());
                    setCurrentStep("Automation failed: " + driverException.getMessage());
                }
            });
            
            response.put("success", true);
            response.put("message", "Automation started successfully!");
            response.put("browserType", browserType);
            response.put("headless", headless);
            response.put("targetMonth", targetMonth);
            
        } catch (Exception e) {
            log.error("Failed to start automation: {}", e.getMessage(), e);
            automationStatus = "error";
            automationError = e.getMessage();
            currentStep = "Failed to start automation";
            
            response.put("success", false);
            response.put("message", "Failed to start automation: " + e.getMessage());
            response.put("error", e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Stop automation
     */
    @PostMapping("/stop")
    public ResponseEntity<Map<String, Object>> stopAutomation() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            log.info("Stopping automation from frontend");
            
            // Update status
            automationStatus = "idle";
            automationProgress = 0;
            currentStep = "Automation stopped by user";
            automationError = null;
            
            // Stop the actual automation service
            seleniumAutomationService.shutdown();
            
            response.put("success", true);
            response.put("message", "Automation stopped successfully");
            
        } catch (Exception e) {
            log.error("Failed to stop automation: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to stop automation: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get automation status (frontend-compatible)
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getAutomationStatus() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            response.put("success", true);
            response.put("status", automationStatus);
            response.put("progress", automationProgress);
            response.put("currentStep", currentStep);
            
            // Add error if present
            if (automationError != null) {
                response.put("error", automationError);
            }
            
            // Add runtime info for all statuses (not just running)
            if (automationStartTime > 0) {
                long runtime = System.currentTimeMillis() - automationStartTime;
                response.put("runtime", runtime);
                
                // Format runtime for display
                long seconds = runtime / 1000;
                long minutes = seconds / 60;
                long hours = minutes / 60;
                String formattedRuntime = String.format("%02d:%02d:%02d", 
                    hours, minutes % 60, seconds % 60);
                response.put("formattedRuntime", formattedRuntime);
            }
            
            response.put("logs", automationLogs);
            
        } catch (Exception e) {
            log.error("Failed to get automation status: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to get status: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Get system configuration
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getSystemConfig() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            response.put("success", true);
            response.put("browserType", efilingProperties.getWebdriver().getBrowserType());
            response.put("headless", efilingProperties.getWebdriver().isHeadless());
            response.put("chromeOptions", efilingProperties.getWebdriver().getChromeOptions());
            response.put("pageLoadTimeout", efilingProperties.getWebdriver().getPageLoadTimeout());
            response.put("elementTimeout", efilingProperties.getWebdriver().getElementTimeout());
            
        } catch (Exception e) {
            log.error("Failed to get system config: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to get config: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * Parse Excel file to extract employee data using ExcelProcessingService
     */
    private List<EmployeeDataDto> parseExcelFile(MultipartFile file) {
        List<EmployeeDataDto> employees = new ArrayList<>();
        
        try {
            // Create temporary file
            Path tempFile = Files.createTempFile("excel_upload_", ".xlsx");
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
            
            try {
                // Use ExcelProcessingService to validate and parse the file
                employees = excelProcessingService.readAndValidateExcelFile(tempFile.toString());
                
                log.info("Successfully parsed and validated Excel file: {} employees found", employees.size());
                
                // Add validation info to logs if there are any errors
                List<String> validationErrors = excelProcessingService.getLastValidationErrors();
                if (!validationErrors.isEmpty()) {
                    addLog("File validation completed with warnings", "warning");
                    for (String error : validationErrors) {
                        addLog("Validation warning: " + error, "warning");
                    }
                } else {
                    addLog("File validation passed successfully", "success");
                }
                
            } finally {
                // Clean up temporary file
                Files.deleteIfExists(tempFile);
            }
            
        } catch (ValidationException e) {
            log.error("Excel file validation failed: {}", e.getMessage());
            addLog("Excel validation failed: " + e.getMessage(), "error");
            // Return empty list but log the validation errors
            List<String> errors = e.getValidationErrors();
            for (String error : errors) {
                addLog("Validation error: " + error, "error");
            }
        } catch (ExcelProcessingException e) {
            log.error("Excel processing failed: {}", e.getMessage());
            addLog("Excel processing failed: " + e.getMessage(), "error");
        } catch (IOException e) {
            log.error("Failed to process uploaded file: {}", e.getMessage());
            addLog("File processing failed: " + e.getMessage(), "error");
        }
        
        return employees;
    }

    // Request/Response DTOs


    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private List<String> errors;
        private String errorCode;

        public static <T> ApiResponseBuilder<T> builder() {
            return new ApiResponseBuilder<>();
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
        public List<String> getErrors() { return errors; }
        public void setErrors(List<String> errors) { this.errors = errors; }
        public String getErrorCode() { return errorCode; }
        public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

        public static class ApiResponseBuilder<T> {
            private boolean success;
            private String message;
            private T data;
            private List<String> errors;
            private String errorCode;

            public ApiResponseBuilder<T> success(boolean success) { this.success = success; return this; }
            public ApiResponseBuilder<T> message(String message) { this.message = message; return this; }
            public ApiResponseBuilder<T> data(T data) { this.data = data; return this; }
            public ApiResponseBuilder<T> errors(List<String> errors) { this.errors = errors; return this; }
            public ApiResponseBuilder<T> errorCode(String errorCode) { this.errorCode = errorCode; return this; }
            public ApiResponse<T> build() {
                ApiResponse<T> response = new ApiResponse<>();
                response.success = this.success;
                response.message = this.message;
                response.data = this.data;
                response.errors = this.errors;
                response.errorCode = this.errorCode;
                return response;
            }
        }
    }
}
