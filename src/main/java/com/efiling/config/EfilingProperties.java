package com.efiling.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;

/**
 * Configuration properties for the E-Filing Automation System.
 * 
 * This class externalizes all configurable parameters including credentials,
 * URLs, timeouts, and browser settings. Properties are loaded from application.yml
 * or environment variables.
 */
@Data
@Component
@ConfigurationProperties(prefix = "efiling")
@Validated
public class EfilingProperties {

    /**
     * Authentication credentials for the e-filing portal
     */
    @NotBlank(message = "Username cannot be blank")
    private String username;

    @NotBlank(message = "Password cannot be blank")
    private String password;

    /**
     * Runtime browser configuration for automation
     */
    private String browserType;

    private boolean headless;

    /**
     * Portal URLs and navigation settings
     */
    @NotBlank(message = "Login URL cannot be blank")
    private String loginUrl = "https://efiling.tatime.gov.al/cats_public/Account/LogOn";

    @NotBlank(message = "Payroll list URL cannot be blank")
    private String payrollListUrl = "/cats_public/Payrolls/PayrollList/NotSubmitted";

    /**
     * Selenium WebDriver configuration
     */
    private WebDriverConfig webdriver = new WebDriverConfig();

    /**
     * Timeout and retry configuration
     */
    private TimeoutConfig timeout = new TimeoutConfig();

    /**
     * File processing configuration
     */
    private FileConfig file = new FileConfig();

    /**
     * Scheduling configuration
     */
    private ScheduleConfig schedule = new ScheduleConfig();

    @Data
    public static class WebDriverConfig {
        private String browserType = "chrome";
        private boolean headless = false;
        private int maxRetries = 3;
        private Duration pageLoadTimeout = Duration.ofSeconds(30);
        private Duration elementTimeout = Duration.ofSeconds(10);
        private String[] chromeOptions = {
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--disable-gpu",
            "--window-size=1920,1080"
        };
    }

    @Data
    public static class TimeoutConfig {
        private Duration loginTimeout = Duration.ofSeconds(10);
        private Duration popupTimeout = Duration.ofMillis(750);
        private Duration employeeSearchTimeout = Duration.ofSeconds(3);
        private Duration monthSelectionTimeout = Duration.ofSeconds(2);
        private Duration betweenOperationsDelay = Duration.ofMillis(500);
        private int maxPopupRetries = 3;
        private int maxPopupCloses = 2;
    }

    @Data
    public static class FileConfig {
        @NotBlank(message = "Input directory cannot be blank")
        private String inputDirectory = "./input";
        
        @NotBlank(message = "Output directory cannot be blank")
        private String outputDirectory = "./output";
        
        @NotBlank(message = "Processed directory cannot be blank")
        private String processedDirectory = "./processed";
        
        @NotNull(message = "Supported extensions cannot be null")
        private String[] supportedExtensions = {".xlsx", ".xls"};
        
        private boolean validateFileStructure = true;
    }

    @Data
    public static class ScheduleConfig {
        private boolean enabled = false;
        private String cron = "0 0 2 * * *"; // Default: 2 AM daily
        private boolean autoRetryFailed = true;
        private int maxRetryAttempts = 3;
        private Duration retryDelay = Duration.ofHours(1);
    }
}
