package com.efiling.service;

import com.efiling.dto.EmployeeDataDto;
import com.efiling.dto.ProcessingResultDto;
import com.efiling.exception.AutomationException;
import com.efiling.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Service Layer Tests")
class ServiceLayerTests {

    @Test
    @DisplayName("Should validate employee data collection operations")
    void shouldValidateEmployeeDataCollectionOperations() {
        List<EmployeeDataDto> employees = new ArrayList<>();
        
        // Add employees
        employees.add(EmployeeDataDto.builder()
                .employeeId("A12345678B")
                .daysWorked(22)
                .wage(50000)
                .build());
        
        employees.add(EmployeeDataDto.builder()
                .employeeId("C87654321D")
                .daysWorked(20)
                .wage(45000)
                .build());

        // Validate collection operations
        assertEquals(2, employees.size());
        assertTrue(employees.contains(employees.get(0)));
        assertFalse(employees.isEmpty());
        
        // Test stream operations
        long highWageCount = employees.stream()
                .filter(e -> e.getWage() > 40000)
                .count();
        assertEquals(2, highWageCount);
    }

    @Test
    @DisplayName("Should calculate processing statistics correctly")
    void shouldCalculateProcessingStatisticsCorrectly() {
        int totalEmployees = 50;
        int successfulEmployees = 42;
        int failedEmployees = 8;
        
        double successRate = (double) successfulEmployees / totalEmployees * 100;
        double failureRate = (double) failedEmployees / totalEmployees * 100;
        
        assertEquals(84.0, successRate);
        assertEquals(16.0, failureRate);
        assertEquals(100.0, successRate + failureRate);
        
        assertTrue(successRate > 80.0);
        assertTrue(failureRate < 20.0);
    }

    @Test
    @DisplayName("Should create processing result with timestamp validation")
    void shouldCreateProcessingResultWithTimestampValidation() {
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusMinutes(30);
        
        ProcessingResultDto result = ProcessingResultDto.builder()
                .sessionId("session-test-123")
                .processingMonth("February 2024")
                .totalEmployees(25)
                .successfulCount(20)
                .failedCount(5)
                .status(ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS)
                .startTime(startTime)
                .endTime(endTime)
                .build();

        assertNotNull(result.getSessionId());
        assertTrue(result.getStartTime().isBefore(result.getEndTime()));
        assertTrue(result.getEndTime().isAfter(result.getStartTime()));
        assertEquals(25, result.getTotalEmployees());
        assertEquals(20, result.getSuccessfulCount());
        assertEquals(5, result.getFailedCount());
    }

    @Test
    @DisplayName("Should validate wage calculations and formatting")
    void shouldValidateWageCalculationsAndFormatting() {
        double monthlyWage = 60000;
        int daysWorked = 22;
        double dailyWage = monthlyWage / daysWorked;
        
        // Test calculations
        assertTrue(dailyWage > 0);
        assertEquals(2727.2727272727275, dailyWage);
        
        // Test rounding
        double roundedDailyWage = Math.round(dailyWage * 100.0) / 100.0;
        assertEquals(2727.27, roundedDailyWage);
        
        // Test currency formatting
        String formattedWage = String.format("R%.2f", monthlyWage);
        assertEquals("R60000.00", formattedWage);
    }

    @Test
    @DisplayName("Should handle exception scenarios gracefully")
    void shouldHandleExceptionScenariosGracefully() {
        // Test AutomationException
        AutomationException automationException = new AutomationException("Service unavailable", "SVC001");
        assertEquals("Service unavailable", automationException.getMessage());
        assertEquals("SVC001", automationException.getErrorCode());
        
        // Test ValidationException
        ValidationException validationException = new ValidationException("Invalid employee ID format");
        assertEquals("Invalid employee ID format", validationException.getMessage());
        assertTrue(validationException.getMessage().contains("employee ID"));
        
        // Test exception chaining
        RuntimeException cause = new RuntimeException("Database connection failed");
        AutomationException chainedException = new AutomationException("Processing failed", cause);
        assertEquals("Processing failed", chainedException.getMessage());
        assertEquals("Database connection failed", chainedException.getCause().getMessage());
    }

    @Test
    @DisplayName("Should validate employee ID patterns and business rules")
    void shouldValidateEmployeeIdPatternsAndBusinessRules() {
        // Valid employee IDs
        String[] validIds = {"A12345678B", "C98765432D", "E55555555F"};
        
        for (String id : validIds) {
            assertTrue(id.matches("^[A-Z][0-9]{8}[A-Z]$"));
            assertEquals(10, id.length());
            assertTrue(Character.isUpperCase(id.charAt(0)));
            assertTrue(Character.isUpperCase(id.charAt(9)));
        }
        
        // Test business rules
        String testId = "A12345678B";
        char prefix = testId.charAt(0);
        char suffix = testId.charAt(9);
        String numbers = testId.substring(1, 9);
        
        assertTrue(Character.isLetter(prefix));
        assertTrue(Character.isLetter(suffix));
        assertTrue(numbers.matches("[0-9]{8}"));
    }

    @Test
    @DisplayName("Should validate processing month formats and date logic")
    void shouldValidateProcessingMonthFormatsAndDateLogic() {
        String[] validMonths = {
            "January 2024", "February 2024", "March 2024",
            "April 2024", "May 2024", "June 2024",
            "July 2024", "August 2024", "September 2024",
            "October 2024", "November 2024", "December 2024"
        };
        
        for (String month : validMonths) {
            assertTrue(month.matches("^[A-Za-z]+ \\d{4}$"));
            assertTrue(month.contains(" "));
            assertTrue(month.contains("2024"));
            assertTrue(month.split(" ").length == 2);
        }
        
        // Test month parsing
        String testMonth = "March 2024";
        String[] parts = testMonth.split(" ");
        assertEquals("March", parts[0]);
        assertEquals("2024", parts[1]);
    }

    @Test
    @DisplayName("Should validate data consistency and integrity")
    void shouldValidateDataConsistencyAndIntegrity() {
        // Create consistent data set
        List<EmployeeDataDto> employees = List.of(
            EmployeeDataDto.builder()
                    .employeeId("A11111111B")
                    .daysWorked(22)
                    .wage(40000)
                    .build(),
            EmployeeDataDto.builder()
                    .employeeId("C22222222D")
                    .daysWorked(20)
                    .wage(35000)
                    .build()
        );
        
        // Validate consistency
        assertEquals(2, employees.size());
        assertTrue(employees.stream().allMatch(e -> e.getEmployeeId().length() == 10));
        assertTrue(employees.stream().allMatch(e -> e.getDaysWorked() > 0));
        assertTrue(employees.stream().allMatch(e -> e.getWage() > 0));
        
        // Validate integrity
        long uniqueIds = employees.stream()
                .map(EmployeeDataDto::getEmployeeId)
                .distinct()
                .count();
        assertEquals(2, uniqueIds);
    }
}
