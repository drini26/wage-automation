package com.efiling.service;

import com.efiling.dto.EmployeeDataDto;
import com.efiling.dto.ProcessingResultDto;
import com.efiling.exception.AutomationException;

import java.util.List;

/**
 * Service interface for Selenium-based web automation.
 * 
 * This service handles the automation of logging into the e-filing portal,
 * navigating to the appropriate sections, and submitting wage reports
 * for multiple employees.
 */
public interface SeleniumAutomationService {

    /**
     * Performs the complete automation process for a list of employees.
     * 
     * @param employees List of employees to process
     * @param targetMonth Target month/year for wage submission
     * @return Processing result with success/failure details
     * @throws AutomationException If automation fails critically
     */
    ProcessingResultDto processEmployees(List<EmployeeDataDto> employees, String targetMonth) 
            throws AutomationException;

    /**
     * Logs into the e-filing portal and navigates to the payroll section.
     * 
     * @return true if login and navigation successful
     * @throws AutomationException If login or navigation fails
     */
    boolean loginAndNavigate() throws AutomationException;

    /**
     * Selects the specified month for wage report submission.
     * 
     * @param targetMonth Month to select (e.g., "January 2024")
     * @return true if month selection successful
     * @throws AutomationException If month selection fails
     */
    boolean selectMonth(String targetMonth) throws AutomationException;

    /**
     * Processes a single employee's wage submission.
     * 
     * @param employee Employee data to submit
     * @return true if submission successful
     * @throws AutomationException If submission fails
     */
    boolean processEmployee(EmployeeDataDto employee) throws AutomationException;

    /**
     * Gets the list of available months in the payroll system.
     * 
     * @return List of available month strings
     * @throws AutomationException If retrieval fails
     */
    List<String> getAvailableMonths() throws AutomationException;

    /**
     * Checks if the automation session is currently active.
     * 
     * @return true if session is active
     */
    boolean isSessionActive();

    /**
     * Gracefully shuts down the automation session.
     */
    void shutdown();

    /**
     * Restarts the automation session with a fresh browser instance.
     * 
     * @throws AutomationException If restart fails
     */
    void restart() throws AutomationException;
}
