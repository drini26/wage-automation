package com.efiling.service.impl;

import com.efiling.dto.EmployeeDataDto;
import com.efiling.exception.ExcelProcessingException;
import com.efiling.exception.ValidationException;
import com.efiling.service.ExcelProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Implementation of ExcelProcessingService.
 * 
 * This service handles reading Excel files, validating employee data,
 * and transforming the data into EmployeeDataDto objects.
 */
@Slf4j
@Service
public class ExcelProcessingServiceImpl implements ExcelProcessingService {

    private static final Pattern ALBANIAN_ID_PATTERN = Pattern.compile("^[A-Za-z]\\d{8}[A-Za-z]$");
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(".xlsx", ".xls");
    
    private List<String> lastValidationErrors = new ArrayList<>();
    
    public ExcelProcessingServiceImpl() {
    }

    @Override
    public List<EmployeeDataDto> readAndValidateExcelFile(String filePath) 
            throws ExcelProcessingException, ValidationException {
        
        log.info("Starting to process Excel file: {}", filePath);
        clearValidationErrors();

        if (!isSupportedExcelFile(filePath)) {
            throw new ExcelProcessingException("Unsupported file format. Supported formats: " + SUPPORTED_EXTENSIONS);
        }

        List<EmployeeDataDto> employees = new ArrayList<>();
        Set<String> uniqueIds = new HashSet<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            log.debug("Processing sheet with {} rows", sheet.getLastRowNum() + 1);

            for (int rowIndex = sheet.getFirstRowNum(); rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                
                if (row == null || isEmptyRow(row)) {
                    log.debug("Skipping empty row: {}", rowIndex);
                    continue;
                }

                try {
                    EmployeeDataDto employee = processRow(row, rowIndex, uniqueIds);
                    if (employee != null) {
                        employees.add(employee);
                        log.debug("Successfully processed employee: {}", employee.getEmployeeId());
                    }
                } catch (ValidationException e) {
                    String errorMsg = String.format("Row %d: %s", rowIndex + 1, e.getMessage());
                    lastValidationErrors.add(errorMsg);
                    log.warn("Validation error in row {}: {}", rowIndex + 1, e.getMessage());
                }
            }

            if (!lastValidationErrors.isEmpty()) {
                log.warn("Excel file processed with {} validation errors", lastValidationErrors.size());
                throw new ValidationException("Excel file contains validation errors", lastValidationErrors);
            }

            log.info("Successfully processed {} employees from Excel file", employees.size());
            return employees;

        } catch (IOException e) {
            log.error("Failed to read Excel file: {}", filePath, e);
            throw new ExcelProcessingException("Failed to read Excel file: " + e.getMessage(), e);
        }
    }

    @Override
    public List<String> validateEmployeeData(List<EmployeeDataDto> employees) {
        List<String> errors = new ArrayList<>();
        Set<String> uniqueIds = new HashSet<>();

        for (int i = 0; i < employees.size(); i++) {
            EmployeeDataDto employee = employees.get(i);
            int rowNumber = i + 1;

            // Validate employee ID format
            if (employee.getEmployeeId() == null || employee.getEmployeeId().trim().isEmpty()) {
                errors.add(String.format("Row %d: Employee ID is required", rowNumber));
            } else if (!ALBANIAN_ID_PATTERN.matcher(employee.getEmployeeId()).matches()) {
                errors.add(String.format("Row %d: Invalid employee ID format: %s", 
                    rowNumber, employee.getEmployeeId()));
            }

            // Check for duplicate IDs
            if (employee.getEmployeeId() != null && !uniqueIds.add(employee.getEmployeeId())) {
                errors.add(String.format("Row %d: Duplicate employee ID: %s", 
                    rowNumber, employee.getEmployeeId()));
            }

            // Validate days worked
            if (employee.getDaysWorked() == null) {
                errors.add(String.format("Row %d: Days worked is required", rowNumber));
            } else if (employee.getDaysWorked() < 0) {
                errors.add(String.format("Row %d: Days worked cannot be negative: %d", 
                    rowNumber, employee.getDaysWorked()));
            }

            // Validate wage
            if (employee.getWage() == null) {
                errors.add(String.format("Row %d: Wage is required", rowNumber));
            } else if (employee.getWage() < 0) {
                errors.add(String.format("Row %d: Wage cannot be negative: %d", 
                    rowNumber, employee.getWage()));
            }
        }

        return errors;
    }

    @Override
    public boolean isSupportedExcelFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }
        
        String lowerCasePath = filePath.toLowerCase();
        return SUPPORTED_EXTENSIONS.stream()
                .anyMatch(lowerCasePath::endsWith);
    }

    @Override
    public List<String> getLastValidationErrors() {
        return new ArrayList<>(lastValidationErrors);
    }

    @Override
    public void clearValidationErrors() {
        lastValidationErrors.clear();
    }

    /**
     * Processes a single row from the Excel sheet.
     */
    private EmployeeDataDto processRow(Row row, int rowIndex, Set<String> uniqueIds) throws ValidationException {
        String employeeId = getCellStringValue(row.getCell(0));
        Integer daysWorked = getCellIntegerValue(row.getCell(1));
        Integer wage = getCellIntegerValue(row.getCell(2));

        // Clean and validate employee ID
        employeeId = cleanAndTrimString(employeeId);
        
        if (employeeId.isEmpty()) {
            throw new ValidationException("Employee ID cannot be empty");
        }

        if (!ALBANIAN_ID_PATTERN.matcher(employeeId).matches()) {
            throw new ValidationException(String.format("Invalid employee ID format: %s", employeeId));
        }

        if (!uniqueIds.add(employeeId)) {
            throw new ValidationException(String.format("Duplicate employee ID: %s", employeeId));
        }

        if (daysWorked == null) {
            throw new ValidationException("Days worked is required and must be a valid number");
        }

        if (wage == null) {
            throw new ValidationException("Wage is required and must be a valid number");
        }

        return EmployeeDataDto.builder()
                .employeeId(employeeId)
                .daysWorked(daysWorked)
                .wage(wage)
                .status(EmployeeDataDto.ProcessingStatus.PENDING)
                .build();
    }

    /**
     * Checks if a row is empty (all cells are blank).
     */
    private boolean isEmptyRow(Row row) {
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellStringValue(cell);
                if (value != null && !value.trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Safely extracts string value from a cell.
     */
    private String getCellStringValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return "";
        }

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    /**
     * Safely extracts integer value from a cell.
     */
    private Integer getCellIntegerValue(Cell cell) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }

        switch (cell.getCellType()) {
            case NUMERIC:
                double numericValue = cell.getNumericCellValue();
                if (numericValue != Math.floor(numericValue) || Double.isInfinite(numericValue)) {
                    return null; // Not an integer
                }
                return (int) numericValue;
            case STRING:
                String stringValue = cell.getStringCellValue().trim();
                if (stringValue.matches("^\\d{1,3}(,\\d{3})*$")) {
                    // Handle formatted numbers with commas
                    return Integer.parseInt(stringValue.replace(",", ""));
                } else if (stringValue.matches("^\\d+$")) {
                    return Integer.parseInt(stringValue);
                }
                return null;
            default:
                return null;
        }
    }

    /**
     * Cleans and trims string input.
     */
    private String cleanAndTrimString(String input) {
        if (input == null) {
            return "";
        }
        return input.replaceAll("[\\s]+", "").trim();
    }
}
