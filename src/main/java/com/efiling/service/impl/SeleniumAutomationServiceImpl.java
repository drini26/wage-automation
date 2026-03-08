package com.efiling.service.impl;

import com.efiling.automation.SeleniumWebDriverService;
import com.efiling.config.EfilingProperties;
import com.efiling.dto.EmployeeDataDto;
import com.efiling.dto.ProcessingResultDto;
import com.efiling.exception.AutomationException;
import com.efiling.service.AutomationLoggingService;
import com.efiling.service.SeleniumAutomationService;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Implementation of SeleniumAutomationService.
 * 
 * This service handles the complete automation workflow for e-filing,
 * including login, navigation, month selection, and employee data submission.
 * 
 * The implementation follows clean architecture principles with proper error handling,
 * logging, and resource management.
 */
@Slf4j
@Service
public class SeleniumAutomationServiceImpl implements SeleniumAutomationService {

    private final EfilingProperties properties;
    private final SeleniumWebDriverService webDriverService;
    private final AutomationLoggingService loggingService;

    private WebDriver driver;
    private WebDriverWait wait;
    private final AtomicBoolean sessionActive = new AtomicBoolean(false);
    private String currentSessionId;

    @Autowired
    public SeleniumAutomationServiceImpl(EfilingProperties properties, 
                                       SeleniumWebDriverService webDriverService,
                                       AutomationLoggingService loggingService) {
        this.properties = properties;
        this.webDriverService = webDriverService;
        this.loggingService = loggingService;
    }

    @Override
    public ProcessingResultDto processEmployees(List<EmployeeDataDto> employees, String targetMonth) 
            throws AutomationException {
        
        String sessionId = UUID.randomUUID().toString();
        this.currentSessionId = sessionId;
        
        log.info("Starting automation session {} for {} employees, target month: {}", 
                sessionId, employees.size(), targetMonth);

        var resultBuilder = ProcessingResultDto.builder()
                .sessionId(sessionId)
                .processingMonth(targetMonth)
                .startTime(LocalDateTime.now())
                .totalEmployees(employees.size());

        List<EmployeeDataDto> successfulEmployees = new ArrayList<>();
        List<EmployeeDataDto> failedEmployees = new ArrayList<>();

        try {
            // Initialize session with real logging
            loggingService.logEvent(sessionId, "Starting automation session", AutomationLoggingService.LogLevel.INFO, 5);
            loggingService.updateStep(sessionId, "Initializing browser...", 10);
            
            sessionActive.set(true);
            
            // Initialize browser (only once)
            driver = webDriverService.createWebDriver();
            wait = webDriverService.createWait(driver);
            loggingService.logEvent(sessionId, "Browser initialized successfully", AutomationLoggingService.LogLevel.SUCCESS, 15);

            // Login and navigate with real logging
            loggingService.updateStep(sessionId, "Logging into e-filing portal...", 20);
            if (!loginAndNavigate()) {
                loggingService.logEvent(sessionId, "Failed to login and navigate to payroll section", AutomationLoggingService.LogLevel.ERROR, 25);
                throw new AutomationException("Failed to login and navigate to payroll section");
            }
            loggingService.logEvent(sessionId, "Successfully logged into e-filing portal", AutomationLoggingService.LogLevel.SUCCESS, 30);

            // Select target month with real logging
            loggingService.updateStep(sessionId, "Selecting target month: " + targetMonth, 35);
            if (!selectMonth(targetMonth)) {
                loggingService.logEvent(sessionId, "Failed to select target month: " + targetMonth, AutomationLoggingService.LogLevel.ERROR, 40);
                throw new AutomationException("Failed to select target month: " + targetMonth);
            }
            loggingService.logEvent(sessionId, "Target month selected successfully", AutomationLoggingService.LogLevel.SUCCESS, 45);

            // Process each employee with real logging
            loggingService.updateStep(sessionId, "Processing employee data...", 50);
            for (int i = 0; i < employees.size(); i++) {
                EmployeeDataDto employee = employees.get(i);
                try {
                    employee.setStatus(EmployeeDataDto.ProcessingStatus.PROCESSING);
                    
                    int progress = 50 + (i * 40 / employees.size()); // Progress from 50% to 90%
                    loggingService.logEvent(sessionId, "Processing employee: " + employee.getEmployeeId(), AutomationLoggingService.LogLevel.INFO, progress);
                    
                    if (processEmployee(employee)) {
                        employee.setStatus(EmployeeDataDto.ProcessingStatus.SUCCESS);
                        employee.setProcessedAt(LocalDateTime.now());
                        successfulEmployees.add(employee);
                        loggingService.logEvent(sessionId, "Successfully processed employee: " + employee.getEmployeeId(), AutomationLoggingService.LogLevel.SUCCESS, progress);
                    } else {
                        employee.setStatus(EmployeeDataDto.ProcessingStatus.FAILED);
                        employee.setErrorMessage("Unknown processing error");
                        failedEmployees.add(employee);
                        loggingService.logEvent(sessionId, "Failed to process employee: " + employee.getEmployeeId(), AutomationLoggingService.LogLevel.WARN, progress);
                    }
                } catch (Exception e) {
                    employee.setStatus(EmployeeDataDto.ProcessingStatus.FAILED);
                    employee.setErrorMessage(e.getMessage());
                    failedEmployees.add(employee);
                    loggingService.logEvent(sessionId, "Error processing employee " + employee.getEmployeeId() + ": " + e.getMessage(), AutomationLoggingService.LogLevel.ERROR, null);
                    log.error("Error processing employee {}: {}", employee.getEmployeeId(), e.getMessage(), e);
                }
            }

            loggingService.updateStep(sessionId, "Finalizing submissions...", 90);
            loggingService.logEvent(sessionId, "Automation completed successfully", AutomationLoggingService.LogLevel.SUCCESS, 100);

            // Determine overall status
            int successfulCount = successfulEmployees.size();
            int failedCount = failedEmployees.size();

            ProcessingResultDto.ProcessingStatus status;
            if (failedCount == 0) {
                status = ProcessingResultDto.ProcessingStatus.COMPLETED;
            } else if (successfulCount == 0) {
                status = ProcessingResultDto.ProcessingStatus.FAILED;
            } else {
                status = ProcessingResultDto.ProcessingStatus.COMPLETED_WITH_ERRORS;
            }

            resultBuilder.status(status)
                    .successfulCount(successfulCount)
                    .failedCount(failedCount)
                    .successfulEmployees(successfulEmployees)
                    .failedEmployees(failedEmployees);

            log.info("Automation session {} completed. Success: {}, Failed: {}", 
                    sessionId, successfulCount, failedCount);

        } catch (Exception e) {
            loggingService.logEvent(sessionId, "Automation failed: " + e.getMessage(), AutomationLoggingService.LogLevel.ERROR, null);
            log.error("Automation session {} failed: {}", sessionId, e.getMessage(), e);
            
            resultBuilder.status(ProcessingResultDto.ProcessingStatus.FAILED)
                    .failedCount(employees.size())
                    .successfulCount(0)
                    .successfulEmployees(Collections.emptyList())
                    .failedEmployees(employees);
            
            throw new AutomationException("Automation session failed: " + e.getMessage(), e);
        } finally {
            sessionActive.set(false);
            loggingService.markSessionInactive(sessionId);
            shutdown();
        }

        ProcessingResultDto result = resultBuilder.build();
        if (result.getEndTime() == null) {
            result.setEndTime(LocalDateTime.now());
        }
        
        return result;
    }

    @Override
    public boolean loginAndNavigate() throws AutomationException {
        try {
            log.info("Logging into e-filing portal");

            log.debug("Navigating to login URL: {}", properties.getLoginUrl());
            driver.get(properties.getLoginUrl());

            // Enter credentials
            WebElement usernameField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@id='UserName' and @name='UserName']")));
            usernameField.sendKeys(properties.getUsername());

            WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@id='Password' and @name='Password']")));
            passwordField.sendKeys(properties.getPassword());

            // Accept terms and conditions
            WebElement acceptTermsCheckbox = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@id='AcceptTermsAndConditions' and @name='AcceptTermsAndConditions']")));
            acceptTermsCheckbox.click();

            // Click login button
            WebElement loginButton = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@type='submit']")));
            loginButton.click();

            // Check for login errors
            try {
                WebDriverWait loginErrorWait = webDriverService.createWait(driver, properties.getTimeout().getLoginTimeout());
                WebElement errorDiv = loginErrorWait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[@class='validation-summary-errors']")));
                if (errorDiv.isDisplayed()) {
                    throw new AutomationException("Login failed: Invalid credentials", "AUTH001");
                }
            } catch (TimeoutException e) {
                // No error div means login was successful
                log.debug("Login successful - no error message detected");
            }

            // Handle post-login popups
            handlePostLoginPopups();

            // Navigate to payroll section
            navigateToPayrollSection();

            log.info("Successfully logged in and navigated to payroll section");
            return true;

        } catch (Exception e) {
            log.error("Login and navigation failed: {}", e.getMessage(), e);
            throw new AutomationException("Login and navigation failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean selectMonth(String targetMonth) throws AutomationException {
        try {
            log.debug("Selecting month: {}", targetMonth);
            
            boolean monthFound = false;
            int attempts = 0;
            int maxAttempts = 3;

            while (!monthFound && attempts < maxAttempts) {
                try {
                    List<WebElement> rows = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                            By.xpath("//div[@class='scrollable']//table[@id='searchResults']//tbody/tr")));

                    for (WebElement row : rows) {
                        WebElement monthCell = row.findElement(By.xpath(".//td[2]"));
                        String monthText = monthCell.getText();

                        if (monthText.toLowerCase().contains(targetMonth.toLowerCase())) {
                            WebElement linkToClick = row.findElement(By.xpath(
                                    ".//td/a[contains(@href, '/cats_public/ReturnSheetDetails/Index/')]"));
                            wait.until(ExpectedConditions.elementToBeClickable(linkToClick));
                            linkToClick.click();
                            monthFound = true;
                            log.debug("Successfully selected month: {}", monthText);
                            break;
                        }
                    }

                    if (!monthFound) {
                        throw new TimeoutException("Month not found: " + targetMonth);
                    }

                } catch (TimeoutException e) {
                    attempts++;
                    log.warn("Month selection attempt {} failed for: {}", attempts, targetMonth);
                    if (attempts >= maxAttempts) {
                        throw new AutomationException("Month not found after " + maxAttempts + " attempts: " + targetMonth, "MONTH001");
                    }
                    Thread.sleep(1000); // Wait before retry
                }
            }

            // Set employee list to show maximum entries
            try {
                WebElement employeeListLengthDropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//div[@id='employeeList_length']//select[@name='employeeList_length']")));
                Select select = new Select(employeeListLengthDropdown);
                select.selectByValue("1000");
                log.debug("Set employee list to show 1000 entries");
            } catch (Exception e) {
                log.warn("Could not set employee list length", e);
            }

            Thread.sleep(properties.getTimeout().getBetweenOperationsDelay().toMillis());
            return true;

        } catch (Exception e) {
            log.error("Month selection failed for: {}", targetMonth, e);
            throw new AutomationException("Month selection failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean processEmployee(EmployeeDataDto employee) throws AutomationException {
        try {
            log.debug("Processing employee: {}", employee.getEmployeeId());

            // Close any existing popups
            closeExistingPopups();

            // Search for employee
            WebElement employeeIdField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("EmployeeIdNumber")));
            employeeIdField.clear();
            employeeIdField.sendKeys(employee.getEmployeeId());

            WebElement searchButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("btnSearch")));
            searchButton.click();

            Thread.sleep(properties.getTimeout().getBetweenOperationsDelay().toMillis());

            // Wait for search results
            WebElement employeeRow = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//table[@id='employeeList' and @data-loaded='true']//tbody/tr")));

            // Click edit link
            WebElement editLink = wait.until(ExpectedConditions.elementToBeClickable(
                    employeeRow.findElement(By.className("editEmployee"))));
            editLink.click();

            // Get current employee data from form
            String currentEmployeeId = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("IdNumber"))).getAttribute("value");
            String employeeName = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("popup-FullName"))).getAttribute("value");
            String currentDaysWorked = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("DaysWorked"))).getAttribute("value");

            // Verify employee ID matches
            if (!currentEmployeeId.trim().equals(employee.getEmployeeId().trim())) {
                throw new AutomationException(String.format("Employee ID mismatch: expected %s, found %s", 
                        employee.getEmployeeId(), currentEmployeeId), "ID_MISMATCH");
            }

            employee.setEmployeeName(employeeName);
            log.debug("Processing employee: {} ({})", employeeName, currentEmployeeId);

            // Update days worked
            WebElement daysWorkedField = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@id='DaysWorked']")));
            if (daysWorkedField.isEnabled()) {
                daysWorkedField.clear();
                daysWorkedField.sendKeys(String.valueOf(employee.getDaysWorked()));
                log.debug("Updated days worked from {} to {}", currentDaysWorked, employee.getDaysWorked());
            } else {
                log.warn("Days worked field is disabled for employee: {}", employee.getEmployeeId());
            }

            // Update wage
            updateWageField(employee);

            // Save the form
            WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[starts-with(@id, 'popupBox') and contains(@style, 'display: block')]")));
            WebElement saveButton = popup.findElement(By.xpath(".//input[@type='submit' and @value='Ruaj']"));
            saveButton.click();

            Thread.sleep(properties.getTimeout().getBetweenOperationsDelay().toMillis());

            log.info("Successfully processed employee: {} ({})", employeeName, employee.getEmployeeId());
            return true;

        } catch (Exception e) {
            log.error("Failed to process employee: {}", employee.getEmployeeId(), e);
            throw new AutomationException("Failed to process employee " + employee.getEmployeeId() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<String> getAvailableMonths() throws AutomationException {
        try {
            List<String> availableMonths = new ArrayList<>();
            
            if (!isSessionActive()) {
                throw new AutomationException("No active session to retrieve available months");
            }

            List<WebElement> rows = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(
                    By.xpath("//div[@class='scrollable']//table[@id='searchResults']//tbody/tr")));

            for (WebElement row : rows) {
                WebElement monthCell = row.findElement(By.xpath(".//td[2]"));
                availableMonths.add(monthCell.getText());
            }

            log.debug("Found {} available months", availableMonths.size());
            return availableMonths;

        } catch (Exception e) {
            log.error("Failed to retrieve available months", e);
            throw new AutomationException("Failed to retrieve available months: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isSessionActive() {
        return sessionActive.get() && driver != null;
    }

    @Override
    public void shutdown() {
        if (sessionActive.compareAndSet(true, false)) {
            log.info("Automation session completed - browser will remain open for inspection");
            // Comment out the automatic browser quit to keep browser open for debugging
            // webDriverService.quitWebDriver(driver);
            // driver = null;
            // wait = null;
            log.info("Browser session left open. Manual browser close may be required.");
        }
    }

    @Override
    public void restart() throws AutomationException {
        log.info("Restarting automation session");
        shutdown();
        // Note: We don't automatically login here as it requires credentials
    }

    /**
     * Handles post-login popups by clicking OK buttons.
     */
    private void handlePostLoginPopups() {
        try {
            boolean hasPopup = true;
            int attempts = 0;
            int maxAttempts = 5;

            while (hasPopup && attempts < maxAttempts) {
                try {
                    WebDriverWait popupWait = webDriverService.createWait(driver, properties.getTimeout().getPopupTimeout());
                    WebElement popup = popupWait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[starts-with(@id, 'popupBox') and contains(@style, 'display: block')]")));
                    WebElement okButton = popup.findElement(By.xpath(
                            ".//div[@class='formHtml']//input[@class='ok' and @type='button' and @value='Ok']"));
                    okButton.click();
                    log.debug("Closed popup attempt {}", attempts + 1);
                } catch (TimeoutException e) {
                    hasPopup = false;
                }
                attempts++;
            }
        } catch (Exception e) {
            log.warn("Error handling post-login popups", e);
        }
    }

    /**
     * Navigates to the payroll section using menu navigation.
     */
    private void navigateToPayrollSection() throws AutomationException {
        try {
            WebElement listePagesatLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(text(), 'List') and contains(text(), 'pagesat')]")));

            Actions actions = new Actions(driver);
            actions.moveToElement(listePagesatLink).perform();

            WebElement listPagesaLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@href, '/cats_public/Payrolls/PayrollList/NotSubmitted')]")));
            listPagesaLink.click();

            log.debug("Successfully navigated to payroll section");

        } catch (Exception e) {
            throw new AutomationException("Failed to navigate to payroll section: " + e.getMessage(), e);
        }
    }

    /**
     * Closes existing popups before processing new employee.
     */
    private void closeExistingPopups() {
        int attempts = 0;
        int maxAttempts = properties.getTimeout().getMaxPopupRetries();
        int closedCount = 0;
        int maxCloses = properties.getTimeout().getMaxPopupCloses();

        while (attempts < maxAttempts && closedCount < maxCloses) {
            try {
                WebDriverWait closeWait = webDriverService.createWait(driver, Duration.ofMillis(500));
                WebElement closeButton = closeWait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[starts-with(@id, 'popupBox') and contains(@style, 'display: block')]//div[@class='closePopup']//a[@class='closeLink']")));
                closeButton.click();
                closedCount++;
                log.debug("Closed popup {}", closedCount);
            } catch (TimeoutException e) {
                // No popup found, continue
                break;
            }
            attempts++;
        }
    }

    /**
     * Updates the wage field based on which field is enabled.
     */
    private void updateWageField(EmployeeDataDto employee) throws AutomationException {
        try {
            // Try TextBox15 first
            try {
                WebElement pagaBruto = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@id='TextBox15']")));
                if (pagaBruto.isEnabled()) {
                    pagaBruto.clear();
                    pagaBruto.sendKeys(String.valueOf(employee.getWage()));
                    log.debug("Updated wage in TextBox15: {}", formatWage(employee.getWage()));
                    return;
                }
            } catch (TimeoutException e) {
                log.debug("TextBox15 not found or disabled, trying TextBox16");
            }

            // Try TextBox16
            try {
                WebElement pagaBrutoSigurime = wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@id='TextBox16']")));
                if (pagaBrutoSigurime.isEnabled()) {
                    pagaBrutoSigurime.clear();
                    pagaBrutoSigurime.sendKeys(String.valueOf(employee.getWage()));
                    log.debug("Updated wage in TextBox16: {}", formatWage(employee.getWage()));
                    return;
                }
            } catch (TimeoutException e) {
                log.debug("TextBox16 not found or disabled");
            }

            throw new AutomationException("Both wage fields (TextBox15 and TextBox16) are disabled or not found", "WAGE_FIELD_DISABLED");

        } catch (Exception e) {
            throw new AutomationException("Failed to update wage field: " + e.getMessage(), e);
        }
    }

    /**
     * Formats wage amount with proper thousand separators.
     */
    private String formatWage(int number) {
        DecimalFormat formatter = new DecimalFormat("#,###");
        return formatter.format(number);
    }
}
