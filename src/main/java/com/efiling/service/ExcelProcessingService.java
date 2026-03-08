package com.efiling.service;

import com.efiling.dto.EmployeeDataDto;
import com.efiling.exception.ExcelProcessingException;
import com.efiling.exception.ValidationException;

import java.util.List;

/**
 * Service interface for processing Excel files containing employee data.
 * 
 * This service handles reading, validating, and transforming Excel files
 * into EmployeeDataDto objects ready for processing by the automation system.
 */
public interface ExcelProcessingService {

    /**
     * Reads and validates an Excel file containing employee data.
     * 
     * @param filePath Path to the Excel file
     * @return List of validated employee data
     * @throws ExcelProcessingException If file cannot be read or processed
     * @throws ValidationException If data validation fails
     */
    List<EmployeeDataDto> readAndValidateExcelFile(String filePath) 
            throws ExcelProcessingException, ValidationException;

    /**
     * Validates employee data according to business rules.
     * 
     * @param employees List of employees to validate
     * @return List of validation errors, empty if all valid
     */
    List<String> validateEmployeeData(List<EmployeeDataDto> employees);

    /**
     * Checks if a file has a supported Excel format.
     * 
     * @param filePath Path to the file to check
     * @return true if file is a supported Excel format
     */
    boolean isSupportedExcelFile(String filePath);

    /**
     * Gets the list of validation errors from the last processing attempt.
     * 
     * @return List of validation errors
     */
    List<String> getLastValidationErrors();

    /**
     * Clears any cached validation errors.
     */
    void clearValidationErrors();
}
