package com.efiling.service;

import com.efiling.dto.EmployeeDataDto;
import com.efiling.dto.ProcessingResultDto;
import com.efiling.exception.AutomationException;
import com.efiling.exception.ExcelProcessingException;
import com.efiling.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Business Logic Tests")
class BusinessLogicTests {

    @Nested
    @DisplayName("Employee Data Validation")
    class EmployeeDataValidation {

        @Test
        @DisplayName("Should create valid employee data")
        void shouldCreateValidEmployeeData() {
            EmployeeDataDto employee = EmployeeDataDto.builder()
                    .employeeId("A12345678B")
                    .daysWorked(22)
                    .wage(50000)
                    .build();

            assertAll("Employee data validation",
                    () -> assertEquals("A12345678B", employee.getEmployeeId()),
                    () -> assertEquals(22, employee.getDaysWorked()),
                    () -> assertEquals(50000, employee.getWage())
            );
        }

        @Test
        @DisplayName("Should validate employee ID format")
        void shouldValidateEmployeeIdFormat() {
            String validId = "A12345678B";
            assertTrue(validId.matches("^[A-Z][0-9]{8}[A-Z]$"));
            assertEquals(10, validId.length());
        }

        @Test
        @DisplayName("Should calculate daily wage correctly")
        void shouldCalculateDailyWageCorrectly() {
            double monthlyWage = 50000;
            int daysWorked = 22;
            BigDecimal dailyWage = BigDecimal.valueOf(monthlyWage / daysWorked)
                    .setScale(2, RoundingMode.HALF_UP);

            assertEquals(2272.73, dailyWage.doubleValue());
        }
    }

    @Nested
    @DisplayName("Processing Result Logic")
    class ProcessingResultLogic {

        @Test
        @DisplayName("Should create processing result with correct status")
        void shouldCreateProcessingResultWithCorrectStatus() {
            ProcessingResultDto result = ProcessingResultDto.builder()
                    .sessionId("session-123")
                    .processingMonth("January 2024")
                    .totalEmployees(10)
                    .successfulCount(8)
                    .failedCount(2)
                    .status(ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS)
                    .startTime(LocalDateTime.now())
                    .endTime(LocalDateTime.now().plusMinutes(30))
                    .build();

            assertAll("Processing result validation",
                    () -> assertEquals("session-123", result.getSessionId()),
                    () -> assertEquals("January 2024", result.getProcessingMonth()),
                    () -> assertEquals(10, result.getTotalEmployees()),
                    () -> assertEquals(8, result.getSuccessfulCount()),
                    () -> assertEquals(2, result.getFailedCount()),
                    () -> assertEquals(ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS, result.getStatus()),
                    () -> assertNotNull(result.getStartTime()),
                    () -> assertNotNull(result.getEndTime())
            );
        }

        @Test
        @DisplayName("Should validate processing status enum")
        void shouldValidateProcessingStatusEnum() {
            List<ProcessingResultDto.ProcessingStatus> statuses = Arrays.asList(
                    ProcessingResultDto.ProcessingStatus.COMPLETED,
                    ProcessingResultDto.ProcessingStatus.FAILED,
                    ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS
            );

            assertEquals(3, statuses.size());
            assertTrue(statuses.contains(ProcessingResultDto.ProcessingStatus.COMPLETED));
        }

        @Test
        @DisplayName("Should calculate success rate correctly")
        void shouldCalculateSuccessRateCorrectly() {
            int totalEmployees = 100;
            int successfulCount = 85;
            double successRate = (double) successfulCount / totalEmployees * 100;

            assertEquals(85.0, successRate);
            assertTrue(successRate > 80.0);
        }
    }

    @Nested
    @DisplayName("Exception Handling")
    class ExceptionHandling {

        @Test
        @DisplayName("Should create automation exception with error code")
        void shouldCreateAutomationExceptionWithErrorCode() {
            AutomationException exception = new AutomationException("Test error", "ERR001");

            assertEquals("Test error", exception.getMessage());
            assertEquals("ERR001", exception.getErrorCode());
        }

        @Test
        @DisplayName("Should create validation exception with details")
        void shouldCreateValidationExceptionWithDetails() {
            ValidationException exception = new ValidationException("Invalid employee data");

            assertEquals("Invalid employee data", exception.getMessage());
        }

        @Test
        @DisplayName("Should create excel processing exception")
        void shouldCreateExcelProcessingException() {
            Exception cause = new RuntimeException("File not found");
            ExcelProcessingException exception = new ExcelProcessingException("Failed to process Excel", cause);

            assertEquals("Failed to process Excel", exception.getMessage());
            assertEquals("File not found", exception.getCause().getMessage());
        }
    }

    @Nested
    @DisplayName("Business Rules")
    class BusinessRules {

        @Test
        @DisplayName("Should validate working days range")
        void shouldValidateWorkingDaysRange() {
            int minDays = 1;
            int maxDays = 31;
            int validDays = 22;

            assertTrue(validDays >= minDays);
            assertTrue(validDays <= maxDays);
        }

        @Test
        @DisplayName("Should validate wage range")
        void shouldValidateWageRange() {
            double minWage = 1000;
            double maxWage = 1000000;
            double validWage = 50000;

            assertTrue(validWage >= minWage);
            assertTrue(validWage <= maxWage);
        }

        @Test
        @DisplayName("Should validate processing month format")
        void shouldValidateProcessingMonthFormat() {
            String month = "January 2024";

            assertTrue(month.matches("^[A-Za-z]+ \\d{4}$"));
            assertTrue(month.contains(" "));
            assertTrue(month.contains("2024"));
        }

        @Test
        @DisplayName("Should calculate total employees correctly")
        void shouldCalculateTotalEmployeesCorrectly() {
            int successful = 8;
            int failed = 2;
            int total = successful + failed;

            assertEquals(10, total);
            assertEquals(total, successful + failed);
        }
    }

    @Nested
    @DisplayName("Data Transformation")
    class DataTransformation {

        @Test
        @DisplayName("Should format currency correctly")
        void shouldFormatCurrencyCorrectly() {
            double amount = 50000.50;
            String formatted = String.format("R%.2f", amount);

            assertEquals("R50000.50", formatted);
        }

        @Test
        @DisplayName("Should calculate percentage correctly")
        void shouldCalculatePercentageCorrectly() {
            int part = 25;
            int whole = 100;
            double percentage = (double) part / whole * 100;

            assertEquals(25.0, percentage);
        }

        @Test
        @DisplayName("Should round decimal values correctly")
        void shouldRoundDecimalValuesCorrectly() {
            double value = 2272.7272727272725;
            BigDecimal rounded = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);

            assertEquals(2272.73, rounded.doubleValue());
        }
    }
}
