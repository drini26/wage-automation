# API Documentation

## Overview

The E-Filing Automation System provides a comprehensive RESTful API for automating wage report submissions to government e-filing portals. This system features both a traditional backend API and a modern frontend integration API, allowing you to process Excel files containing employee data, validate files, monitor automation progress in real-time, and manage browser automation sessions.

## Base URLs

```
Backend API:        http://localhost:8080/api/automation
Frontend API:       http://localhost:8080/api/efiling
Frontend UI:        http://localhost:3000
Health & Metrics:    http://localhost:8080/api/actuator
```

## Authentication

Currently, API does not require authentication. However, in production environments, it's recommended to implement proper authentication and authorization mechanisms.

## Common Response Format

All API responses follow a consistent format:

```json
{
  "success": boolean,
  "message": "string",
  "data": object,
  "errors": ["string"],
  "errorCode": "string"
}
```

- **success**: Indicates if the request was successful
- **message**: Human-readable message describing the result
- **data**: The response payload (varies by endpoint)
- **errors**: Array of error messages (present only when there are validation errors)
- **errorCode**: Machine-readable error code (present only for specific errors)

---

## Frontend Integration API

### 1. Start Automation

**Endpoint:** `POST /api/efiling/automate`

Starts automation with frontend configuration including file upload, browser settings, and credentials.

#### Request (multipart/form-data)

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| username | String | Yes | E-filing portal username |
| password | String | Yes | E-filing portal password |
| targetMonth | String | Yes | Target month for wage reporting |
| browserType | String | Yes | Browser type (chrome/edge) |
| headless | Boolean | Yes | Run browser in headless mode |
| file | File | No | Excel file with employee data |
| employees | Array | Yes | Employee data (alternative to file upload) |

#### Response

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Automation started successfully!",
  "browserType": "chrome",
  "headless": false,
  "targetMonth": "2024-01"
}
```

### 2. Get Real-time Status

**Endpoint:** `GET /api/efiling/status`

Retrieves current automation status with real-time progress updates.

#### Response

**Success Response (200 OK):**
```json
{
  "success": true,
  "status": "running",
  "progress": 65,
  "currentStep": "Processing employee data...",
  "runtime": 45000,
  "logs": [
    {
      "timestamp": 1705123456789,
      "message": "Processing employee data...",
      "type": "info"
    }
  ]
}
```

### 3. Stop Automation

**Endpoint:** `POST /api/efiling/stop`

Stops the currently running automation process.

#### Response

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Automation stopped successfully"
}
```

### 4. Test Browser Connection

**Endpoint:** `POST /api/efiling/test-browser/{browserType}`

Tests if the specified browser can be initialized properly.

#### Parameters

| Parameter | Type | Description |
|-----------|------|-------------|
| browserType | String | Browser type (chrome/edge) |

#### Response

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Chrome browser connection successful",
  "browserType": "chrome"
}
```

### 5. Get System Configuration

**Endpoint:** `GET /api/efiling/config`

Retrieves current system configuration.

#### Response

**Success Response (200 OK):**
```json
{
  "success": true,
  "browserType": "chrome",
  "headless": false,
  "chromeOptions": ["--no-sandbox", "--disable-dev-shm-usage"],
  "pageLoadTimeout": 60,
  "elementTimeout": 10
}
```

### 6. CORS Test

**Endpoint:** `GET /api/efiling/cors-test`

Tests CORS configuration for frontend integration.

#### Response

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "CORS is working!",
  "timestamp": 1705123456789
}
```

---

## Backend Processing API

### 1. Process Employees

**Endpoint:** `POST /api/automation/process`

Processes employee data from an Excel file and submits wage reports to e-filing portal.

#### Request Body

```json
{
  "filePath": "/path/to/employees.xlsx",
  "targetMonth": "January 2024"
}
```

#### Parameters

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| filePath | String | Yes | Absolute path to Excel file |
| targetMonth | String | Yes | Target month for wage reporting (e.g., "January 2024") |

#### Response

**Success Response (200 OK):**
```json
{
  "success": true,
  "message": "Processing completed successfully",
  "data": {
    "sessionId": "session_12345",
    "successfulCount": 45,
    "failedCount": 2,
    "totalEmployees": 47,
    "processingTime": "00:05:23",
    "successfulEmployees": [
      {
        "employeeId": "A12345678B",
        "status": "COMPLETED",
        "submissionId": "SUB_001",
        "message": "Successfully submitted"
      }
    ],
    "failedEmployees": [
      {
        "employeeId": "C87654321D",
        "status": "FAILED",
        "error": "Network timeout during submission"
      }
    ]
  }
}
```

---

## Error Codes

| Error Code | Description |
|------------|-------------|
| LOGIN_FAILED | Failed to login to e-filing portal |
| NAVIGATION_ERROR | Failed to navigate to required pages |
| SUBMISSION_FAILED | Failed to submit wage report |
| NETWORK_ERROR | Network connectivity issues |
| TIMEOUT_ERROR | Operation timed out |
| INVALID_CAPTCHA | CAPTCHA validation failed |
| SESSION_EXPIRED | User session has expired |
| BROWSER_INIT_FAILED | Browser initialization failed |
| FILE_PROCESSING_ERROR | Excel file processing failed |

---

## Frontend Integration Guide

### Real-time Status Monitoring

The frontend API provides real-time status updates through polling:

```javascript
// Poll for status updates every 2 seconds
const pollStatus = async () => {
  const response = await fetch('/api/efiling/status');
  const status = await response.json();
  
  if (status.data.status === 'completed') {
    clearInterval(pollInterval);
    // Handle completion
  } else if (status.data.status === 'error') {
    clearInterval(pollInterval);
    // Handle error
  } else {
    // Update UI with progress
    updateProgress(status.data.progress, status.data.currentStep);
  }
};

const pollInterval = setInterval(pollStatus, 2000);
```

---

## Security Considerations

1. **Credentials**: Store credentials securely using environment variables or secret management
2. **HTTPS**: Use HTTPS in production environments
3. **Input Validation**: All inputs are validated before processing
4. **CORS**: Restrict CORS origins in production
5. **File Upload**: Validate file types and sizes
6. **Session Management**: Implement proper session timeout and cleanup
7. **Error Messages**: Avoid exposing sensitive information in error responses

---

## Browser Requirements

**Administrator privileges may be required** to run browser automation:
- On Windows: Run your terminal/command prompt as Administrator
- On macOS/Linux: Use `sudo` or ensure your user has proper permissions
- The application attempts to configure browsers to avoid admin requirements
- If you encounter permission errors, try running the application as an administrator
