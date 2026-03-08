package com.efiling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.CrossOrigin;

/**
 * Main Spring Boot application class for the E-Filing Automation System.
 * 
 * This application automates the process of logging into government e-filing portals
 * and submitting wage reports for employees. It follows clean architecture principles
 * with proper separation of concerns.
 * 
 * @author E-Filing Automation Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:3001", "http://127.0.0.1:3001"})
public class EfilingAutomationApplication {

    public static void main(String[] args) {
        SpringApplication.run(EfilingAutomationApplication.class, args);
    }
}
