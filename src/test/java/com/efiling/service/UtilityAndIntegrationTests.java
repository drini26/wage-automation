package com.efiling.service;

import com.efiling.dto.EmployeeDataDto;
import com.efiling.dto.ProcessingResultDto;
import com.efiling.exception.AutomationException;
import com.efiling.exception.ExcelProcessingException;
import com.efiling.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Utility and Integration Tests")
class UtilityAndIntegrationTests {

    @Test
    @DisplayName("Should generate unique session IDs correctly")
    void shouldGenerateUniqueSessionIdsCorrectly() {
        String sessionId1 = UUID.randomUUID().toString();
        String sessionId2 = UUID.randomUUID().toString();
        
        assertNotNull(sessionId1);
        assertNotNull(sessionId2);
        assertNotEquals(sessionId1, sessionId2);
        assertTrue(sessionId1.length() > 0);
        assertTrue(sessionId2.length() > 0);
        
        // Test UUID format
        assertTrue(sessionId1.matches("^[a-f0-9-]{36}$"));
        assertTrue(sessionId2.matches("^[a-f0-9-]{36}$"));
    }

    @Test
    @DisplayName("Should calculate processing duration correctly")
    void shouldCalculateProcessingDurationCorrectly() {
        LocalDateTime startTime = LocalDateTime.of(2024, 1, 15, 10, 0, 0);
        LocalDateTime endTime = LocalDateTime.of(2024, 1, 15, 10, 30, 45);
        
        Duration duration = Duration.between(startTime, endTime);
        
        assertEquals(30, duration.toMinutes());
        assertEquals(45, duration.toSecondsPart());
        assertEquals(1845, duration.getSeconds());
    }

    @Test
    @DisplayName("Should perform precise financial calculations")
    void shouldPerformPreciseFinancialCalculations() {
        // Test BigDecimal for financial calculations
        BigDecimal monthlyWage = new BigDecimal("55000.00");
        BigDecimal daysWorked = new BigDecimal("22");
        BigDecimal dailyWage = monthlyWage.divide(daysWorked, 2, RoundingMode.HALF_UP);
        
        assertEquals(new BigDecimal("2500.00"), dailyWage);
        
        // Test percentage calculations
        BigDecimal successCount = new BigDecimal("45");
        BigDecimal totalCount = new BigDecimal("50");
        BigDecimal successRate = successCount.divide(totalCount, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        
        assertEquals(new BigDecimal("90.0000"), successRate);
    }

    @Test
    @DisplayName("Should validate employee data edge cases")
    void shouldValidateEmployeeDataEdgeCases() {
        // Test minimum values
        EmployeeDataDto minEmployee = EmployeeDataDto.builder()
                .employeeId("A00000001B")
                .daysWorked(1)
                .wage(1000)
                .build();
        
        assertEquals(1, minEmployee.getDaysWorked());
        assertEquals(1000, minEmployee.getWage());
        assertTrue(minEmployee.getEmployeeId().matches("^[A-Z][0-9]{8}[A-Z]$"));
        
        // Test maximum reasonable values
        EmployeeDataDto maxEmployee = EmployeeDataDto.builder()
                .employeeId("Z99999999Y")
                .daysWorked(31)
                .wage(1000000)
                .build();
        
        assertEquals(31, maxEmployee.getDaysWorked());
        assertEquals(1000000, maxEmployee.getWage());
        assertTrue(maxEmployee.getEmployeeId().matches("^[A-Z][0-9]{8}[A-Z]$"));
    }

    @Test
    @DisplayName("Should handle string operations and formatting")
    void shouldHandleStringOperationsAndFormatting() {
        String employeeId = "A12345678B";
        String processingMonth = "March 2024";
        double wage = 50000.50;
        
        // Test string manipulation
        String prefix = employeeId.substring(0, 1);
        String suffix = employeeId.substring(9);
        String numbers = employeeId.substring(1, 9);
        
        assertEquals("A", prefix);
        assertEquals("B", suffix);
        assertEquals("12345678", numbers);
        
        // Test month formatting
        String[] monthParts = processingMonth.split(" ");
        assertEquals("March", monthParts[0]);
        assertEquals("2024", monthParts[1]);
        
        // Test currency formatting
        String formattedWage = String.format("R%,.2f", wage);
        assertTrue(formattedWage.contains("R"));
        assertTrue(formattedWage.contains("50,000.50"));
    }

    @Test
    @DisplayName("Should validate processing result status transitions")
    void shouldValidateProcessingResultStatusTransitions() {
        ProcessingResultDto.ProcessingStatus[] allStatuses = ProcessingResultDto.ProcessingStatus.values();
        
        // Test all status values exist
        assertTrue(allStatuses.length >= 3);
        
        // Test specific status values
        assertTrue(java.util.Arrays.asList(allStatuses).contains(ProcessingResultDto.ProcessingStatus.COMPLETED));
        assertTrue(java.util.Arrays.asList(allStatuses).contains(ProcessingResultDto.ProcessingStatus.FAILED));
        assertTrue(java.util.Arrays.asList(allStatuses).contains(ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS));
        
        // Test status string representation
        assertEquals("COMPLETED", ProcessingResultDto.ProcessingStatus.COMPLETED.name());
        assertEquals("FAILED", ProcessingResultDto.ProcessingStatus.FAILED.name());
        assertEquals("COMPLETED_WITH_ERRORS", ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS.name());
    }

    @Test
    @DisplayName("Should handle exception inheritance and properties")
    void shouldHandleExceptionInheritanceAndProperties() {
        // Test exception hierarchy
        AutomationException automationException = new AutomationException("Test automation error", "AUT001");
        ValidationException validationException = new ValidationException("Test validation error");
        ExcelProcessingException excelException = new ExcelProcessingException("Test Excel error");
        
        // Test all are RuntimeExceptions
        assertTrue(automationException instanceof RuntimeException);
        assertTrue(validationException instanceof RuntimeException);
        assertTrue(excelException instanceof RuntimeException);
        
        // Test exception properties
        assertEquals("Test automation error", automationException.getMessage());
        assertEquals("AUT001", automationException.getErrorCode());
        assertEquals("Test validation error", validationException.getMessage());
        assertEquals("Test Excel error", excelException.getMessage());
        
        // Test exception with cause
        RuntimeException cause = new RuntimeException("Root cause");
        AutomationException exceptionWithCause = new AutomationException("Wrapper exception", cause);
        
        assertEquals("Wrapper exception", exceptionWithCause.getMessage());
        assertEquals("Root cause", exceptionWithCause.getCause().getMessage());
    }

    @Test
    @DisplayName("Should validate collection and stream operations")
    void shouldValidateCollectionAndStreamOperations() {
        // Create test data
        List<EmployeeDataDto> employees = new ArrayList<>();
        employees.add(EmployeeDataDto.builder().employeeId("A11111111B").daysWorked(22).wage(40000).build());
        employees.add(EmployeeDataDto.builder().employeeId("C22222222D").daysWorked(20).wage(35000).build());
        employees.add(EmployeeDataDto.builder().employeeId("E33333333F").daysWorked(25).wage(45000).build());
        
        // Test collection operations
        assertEquals(3, employees.size());
        assertFalse(employees.isEmpty());
        
        // Test stream operations
        long highWageCount = employees.stream()
                .filter(e -> e.getWage() >= 40000)
                .count();
        assertEquals(2, highWageCount);
        
        double totalWage = employees.stream()
                .mapToDouble(EmployeeDataDto::getWage)
                .sum();
        assertEquals(120000.0, totalWage);
        
        double averageWage = totalWage / employees.size();
        assertEquals(40000.0, averageWage);
        
        // Test filtering and mapping
        java.util.List<String> employeeIds = employees.stream()
                .filter(e -> e.getDaysWorked() > 20)
                .map(EmployeeDataDto::getEmployeeId)
                .sorted()
                .toList();
        
        assertEquals(2, employeeIds.size());
        assertTrue(employeeIds.contains("A11111111B"));
        assertTrue(employeeIds.contains("E33333333F"));
    }
}
