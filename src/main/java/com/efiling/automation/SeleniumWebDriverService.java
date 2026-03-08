package com.efiling.automation;

import com.efiling.config.EfilingProperties;
import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Service for managing Selenium WebDriver instances.
 * 
 * This service handles WebDriver initialization, configuration,
 * and cleanup with proper resource management.
 */
@Slf4j
@Service
public class SeleniumWebDriverService {

    private final EfilingProperties properties;

    public SeleniumWebDriverService(EfilingProperties properties) {
        this.properties = properties;
    }

    /**
     * Creates and configures a new WebDriver instance.
     * 
     * @return Configured WebDriver instance
     */
    public WebDriver createWebDriver() {
        log.info("Initializing WebDriver with browser type: {}", properties.getWebdriver().getBrowserType());

        try {
            switch (properties.getWebdriver().getBrowserType().toLowerCase()) {
                case "chrome":
                    return createChromeDriver();
                case "edge":
                    return createEdgeDriver();
                default:
                    throw new IllegalArgumentException("Unsupported browser type: " + properties.getWebdriver().getBrowserType());
            }
        } catch (Exception e) {
            log.error("Failed to initialize WebDriver", e);
            throw new RuntimeException("WebDriver initialization failed", e);
        }
    }

    /**
     * Creates a WebDriverWait with configured timeout.
     * 
     * @param driver WebDriver instance
     * @return WebDriverWait with configured timeout
     */
    public WebDriverWait createWait(WebDriver driver) {
        return new WebDriverWait(driver, properties.getWebdriver().getElementTimeout());
    }

    /**
     * Creates a WebDriverWait with custom timeout.
     * 
     * @param driver WebDriver instance
     * @param timeout Custom timeout duration
     * @return WebDriverWait with custom timeout
     */
    public WebDriverWait createWait(WebDriver driver, Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }

    /**
     * Safely quits the WebDriver and releases resources.
     * 
     * @param driver WebDriver instance to quit
     */
    public void quitWebDriver(WebDriver driver) {
        if (driver != null) {
            try {
                log.debug("Quitting WebDriver");
                driver.quit();
                log.debug("WebDriver quit successfully");
            } catch (Exception e) {
                log.warn("Error while quitting WebDriver", e);
            }
        }
    }

    /**
     * Creates and configures Chrome WebDriver.
     * 
     * @return Configured ChromeDriver instance
     */
    private WebDriver createChromeDriver() {
        log.debug("Setting up Chrome WebDriver");
        
        try {
            WebDriverManager.chromedriver().setup();

            ChromeOptions options = new ChromeOptions();
            
            // Chrome options to avoid admin privilege requirement
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-plugins");
            options.addArguments("--disable-background-timer-throttling");
            options.addArguments("--disable-backgrounding-occluded-windows");
            options.addArguments("--disable-renderer-backgrounding");
            options.addArguments("--disable-features=VizDisplayCompositor");
            
            // Add user data directory to avoid admin requirement
            String userDataDir = System.getProperty("java.io.tmpdir") + "\\chrome_user_data";
            options.addArguments("--user-data-dir=" + userDataDir);
            
            // Set headless mode if configured
            if (properties.getWebdriver().isHeadless()) {
                options.addArguments("--headless");
                log.debug("Chrome configured in headless mode");
            }

            ChromeDriver driver = new ChromeDriver(options);
            driver.manage().timeouts().pageLoadTimeout(properties.getWebdriver().getPageLoadTimeout());

            log.info("Chrome WebDriver initialized successfully");
            return driver;
        } catch (Exception e) {
            log.error("Failed to initialize Chrome WebDriver: {}", e.getMessage());
            throw new RuntimeException("Chrome WebDriver initialization failed. Try running as administrator or check antivirus settings", e);
        }
    }
    
    /**
     * Creates and configures Edge WebDriver.
     * 
     * @return Configured EdgeDriver instance
     */
    private WebDriver createEdgeDriver() {
        log.debug("Setting up Edge WebDriver");
        
        try {
            WebDriverManager.edgedriver().setup();

            EdgeOptions options = new EdgeOptions();

            // Edge-specific options for stability and compatibility
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-plugins");
            options.addArguments("--disable-background-timer-throttling");
            options.addArguments("--disable-backgrounding-occluded-windows");
            options.addArguments("--disable-renderer-backgrounding");
            options.addArguments("--disable-features=VizDisplayCompositor");
            options.addArguments("--disable-web-security");
            options.addArguments("--allow-running-insecure-content");
            options.addArguments("--disable-features=TranslateUI");
            options.addArguments("--disable-ipc-flooding-protection");

            // Add user data directory to avoid admin requirement
            String userDataDir = System.getProperty("java.io.tmpdir") + "\\edge_user_data";
            options.addArguments("--user-data-dir=" + userDataDir);

            // Add any custom Edge options if configured
            if (properties.getWebdriver().getChromeOptions() != null) {
                log.debug("Adding custom options to Edge WebDriver");
                for (String option : properties.getWebdriver().getChromeOptions()) {
                    options.addArguments(option);
                }
            }

            // Set headless mode if configured
            if (properties.getWebdriver().isHeadless()) {
                options.addArguments("--headless");
                log.debug("Edge configured in headless mode");
            }

            EdgeDriver driver = new EdgeDriver(options);
            driver.manage().timeouts().pageLoadTimeout(properties.getWebdriver().getPageLoadTimeout());

            log.info("Edge WebDriver initialized successfully");
            return driver;
        } catch (Exception e) {
            log.error("Failed to initialize Edge WebDriver: {}", e.getMessage());
            throw new RuntimeException("Edge WebDriver initialization failed: " + e.getMessage(), e);
        }
    }
}
