# E-Filing Automation System

A production-grade Spring Boot application that automates the process of logging into government e-filing portal and submitting wage reports for employees. This system transforms manual Excel-based wage reporting into an automated, scalable, and reliable process.

## 💼 Business Value & Practical Impact

### The Manual Processing Challenge

For companies with **30-40+ employees**, manual wage report filing becomes increasingly time-consuming and error-prone:

- **Small Companies (10-30 employees)**: 1 hour of manual data entry per filing period
- **Medium Companies (30-100 employees)**: 2-3 hours of repetitive work with high error risk
- **Large Companies (100+ employees)**: 4+ hours of manual processing, sometimes requiring multiple staff members

### Automation Benefits

This automation system delivers **90% time reduction** in wage report processing:

| Company Size     | Manual Time | Automated Time | Time Saved |
|------------------|-------------|----------------|------------|
| 10-30 employees  | 1 hour      | 5-10 minutes   | **+90%**   |
| 30-100 employees | 2-3 hours   | 10-15 minutes  | **+90%**   |
| 100+ employees   | 4+ hours    | 15-20 minutes  | **+90%**   |

### Key Business Advantages

- **🚀 Massive Time Savings**: Reduce filing time from hours to minutes
- **💰 Cost Reduction**: Free up staff for higher-value activities
- **📊 Accuracy Improvement**: Eliminate manual data entry errors
- **🔄 Consistency**: Standardized filing process across all periods
- **📈 Scalability**: Handle unlimited employees without additional time investment
- **⏰ Deadline Compliance**: Never miss filing deadlines due to processing delays

### Real-World Impact

For a company with **100 employees**:
- **Before**: 4 hours of manual work per filing period
- **After**: 15 mins of automated processing
- **Annual Savings**: 50+ hours of staff time per year (100 employees)

## 🚀 Features

- **Automated Web Automation**: Uses Selenium WebDriver to automate login and data submission
- **Excel Processing**: Reads and validates employee data from Excel files
- **REST API**: RESTful endpoints for manual triggering and monitoring
- **Scheduled Processing**: Configurable cron-based scheduling for automatic processing
- **Error Handling**: Comprehensive error handling with retry mechanisms
- **Production Ready**: Docker support, logging, monitoring, and configuration management
- **Clean Architecture**: Follows SOLID principles with proper separation of concerns

## 🚀 Quick Start

### Starting the Automation

1. **Access the Web Interface**
   - Open your browser and navigate to `http://localhost:3000`
   - The application will load the automation configuration form

2. **Configure Required Settings**
   - **Browser Selection**: Choose between Chrome or Edge (test connection first)
   - **Authentication**: Enter your e-filing portal username and password
   - **File Upload**: Upload your Excel file with employee data (required)
   - **Target Period**: Select the month for wage reporting (required)

3. **Start the Process**
   - Click "Start Automation" once all required fields are completed
   - The button will be disabled until all required information is provided
   - Monitor progress in real-time on the status page

4. **Monitor Progress**
   - View real-time status updates and progress indicators
   - Check activity logs for detailed step-by-step information
   - Browser will remain open after completion for inspection

### Required Information Upfront

The application requires the following information **before** starting automation:
- ✅ Username and password for e-filing portal
- ✅ Excel file with employee data (.xlsx or .xls format)
- ✅ Target month for wage reporting
- ✅ Browser type selection (Chrome/Edge)
- ✅ Browser settings (headless/visible mode)

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Google Chrome or Microsoft Edge (for Selenium WebDriver)
- Node.js 16+ and npm (for frontend development)
- Docker (optional, for containerized deployment)

### ⚠️ Important Browser Requirements

**Administrator privileges may be required** to run the browser automation:
- On Windows: Run your terminal/command prompt as Administrator
- On macOS/Linux: Use `sudo` or ensure your user has proper permissions
- The application attempts to configure browsers to avoid admin requirements, but some systems may still need elevated privileges
- If you encounter permission errors, try running the application as an administrator

## 🚀 Installation

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd e-filing-automation
   ```

2. **Configure application**
   ```bash
   cp src/main/resources/application.yml src/main/resources/application-dev.yml
   ```
   
   Edit `application-dev.yml` with your credentials:
   ```yaml
   efiling:
     username: your_username
     password: your_password
   ```

3. **Build the backend application**
   ```bash
   mvn clean install
   ```

4. **Run the backend application**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=development
   ```

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start the frontend development server**
   ```bash
   npm start
   ```

   The frontend will be available at `http://localhost:3000`

### Full Application Startup

1. Start the backend (port 8080)
2. Start the frontend (port 3000)
3. Open `http://localhost:3000` in your browser
4. Configure your automation settings and start using the application

### Docker Deployment

1. **Build the Docker image**
   ```bash
   docker build -t e-filing-automation:latest .
   ```

2. **Run with Docker Compose**
   ```bash
   docker-compose up -d
   ```

3. **Run standalone**
   ```bash
   docker run -d \
     --name e-filing-automation \
     -p 8080:8080 \
     -e EFILING_USERNAME=your_username \
     -e EFILING_PASSWORD=your_password \
     -v $(pwd)/input:/app/input \
     -v $(pwd)/output:/app/output \
     e-filing-automation:latest
   ```

## 📁 Project Structure

```
e-filing-automation/
├── frontend/                   # React frontend application
│   ├── public/                # Static assets
│   ├── src/
│   │   ├── components/        # React components
│   │   │   ├── AutomationForm.js
│   │   │   ├── Dashboard.js
│   │   │   ├── Header.js
│   │   │   └── StatusMonitor.js
│   │   ├── contexts/          # React contexts
│   │   │   └── AutomationContext.js
│   │   ├── services/          # API services
│   │   │   └── automationService.js
│   │   ├── App.js            # Main React component
│   │   ├── index.js         # React entry point
│   │   └── index.css        # Global styles
│   ├── .env.example          # Environment variables example
│   ├── Dockerfile            # Frontend Docker configuration
│   ├── package.json
│   ├── package-lock.json
│   ├── postcss.config.js     # PostCSS configuration
│   ├── tailwind.config.js    # Tailwind CSS configuration
│   └── README.md             # Frontend-specific README
├── src/main/java/com/efiling/
│   ├── automation/             # Selenium WebDriver services
│   │   └── SeleniumWebDriverService.java
│   ├── config/                 # Configuration properties
│   │   ├── CorsConfig.java
│   │   ├── EfilingProperties.java
│   │   └── WebConfig.java
│   ├── controller/             # REST API controllers
│   │   ├── AutomationLogController.java
│   │   └── EfilingAutomationController.java
│   ├── dto/                    # Data Transfer Objects
│   │   ├── EmployeeDataDto.java
│   │   └── ProcessingResultDto.java
│   ├── exception/              # Custom exceptions
│   │   ├── AutomationException.java
│   │   ├── ExcelProcessingException.java
│   │   └── ValidationException.java
│   ├── service/                # Service interfaces
│   │   ├── AutomationLoggingService.java
│   │   ├── ExcelProcessingService.java
│   │   ├── ScheduledAutomationService.java
│   │   └── SeleniumAutomationService.java
│   ├── service/impl/           # Service implementations
│   │   ├── AutomationLoggingServiceImpl.java
│   │   ├── ExcelProcessingServiceImpl.java
│   │   ├── ScheduledAutomationServiceImpl.java
│   │   └── SeleniumAutomationServiceImpl.java
│   └── EfilingAutomationApplication.java  # Main application class
├── src/test/java/com/efiling/  # Test classes
├── src/main/resources/          # Configuration files
│   ├── application.yml
│   ├── log4j.properties
│   └── images/                 # Application images
│       ├── icon.png
│       └── logo.png
├── input/                      # Input directory for Excel files
├── output/                     # Output directory for processed files
├── processed/                  # Directory for processed files
├── logs/                       # Application logs
├── docs/                       # Documentation
│   ├── api-documentation.md
│   └── deployment-guide.md
├── .gitignore                  # Git ignore file
├── pom.xml                     # Maven configuration
├── Dockerfile                  # Docker configuration
├── docker-compose.yml          # Docker Compose configuration
└── README.md                  # This file
```

## 🔧 Configuration

The application uses YAML configuration with the following key settings:

### Authentication
```yaml
efiling:
  username: ${EFILING_USERNAME:your_username}
  password: ${EFILING_PASSWORD:your_password}
```

### WebDriver Configuration
```yaml
efiling:
  webdriver:
    browser-type: chrome
    headless: false
    chrome-options:
      - "--no-sandbox"
      - "--disable-dev-shm-usage"
```

### Scheduling
```yaml
efiling:
  schedule:
    enabled: true
    cron: "0 0 2 * * *"  # Daily at 2 AM
    auto-retry-failed: true
```

## 📊 API Endpoints

### Frontend Integration

- `POST /api/efiling/automate` - Start automation with frontend configuration
- `POST /api/efiling/stop` - Stop running automation
- `GET /api/efiling/status` - Get real-time automation status
- `POST /api/efiling/test-browser/{browserType}` - Test browser connection
- `GET /api/efiling/config` - Get system configuration
- `GET /api/efiling/cors-test` - CORS testing endpoint

### Backend Processing Operations

- `POST /api/automation/process` - Process employees from Excel file
- `POST /api/automation/process-async` - Async processing
- `POST /api/automation/validate` - Validate Excel file

### Monitoring & Control

- `GET /api/automation/status` - System status
- `GET /api/automation/months` - Available months
- `POST /api/automation/shutdown` - Shutdown automation session

### Health & Metrics

- `GET /api/actuator/health` - Application health
- `GET /api/actuator/info` - Application info
- `GET /api/actuator/metrics` - Application metrics

## 🌐 Frontend Features

### Modern React Interface

- **Responsive Design**: Works on desktop and mobile devices
- **Real-time Status Monitoring**: Live updates of automation progress
- **Interactive Dashboard**: Clean, intuitive user interface
- **File Upload**: Drag-and-drop Excel file upload with preview
- **Browser Configuration**: Choose between Chrome and Edge browsers
- **Authentication Management**: Secure credential handling
- **Progress Tracking**: Visual progress bars and step indicators
- **Error Handling**: User-friendly error messages and recovery options

### Key Components

1. **Dashboard**: Overview and quick access to all features
2. **Automation Form**: Configuration and automation startup
3. **Status Monitor**: Real-time monitoring with live updates
4. **Header**: Navigation and user interface controls

### Using the Web Interface

1. **Access the Application**: Open `http://localhost:3000`
2. **Configure Browser**: Select Chrome or Edge, test connection
3. **Enter Credentials**: Provide your e-filing username and password
4. **Upload Excel File**: Drag and drop or browse for employee data
5. **Select Target Month**: Choose the month for wage reporting
6. **Start Automation**: Click the start button and monitor progress
7. **Monitor Status**: View real-time updates on the Status Monitor page

### Process Excel File via API

```bash
curl -X POST http://localhost:8080/api/automation/process \
  -H "Content-Type: application/json" \
  -d '{
    "filePath": "/app/input/employees.xlsx",
    "targetMonth": "January 2024"
  }'
```

### Validate Excel File

```bash
curl -X POST http://localhost:8080/api/automation/validate \
  -H "Content-Type: application/json" \
  -d '{
    "filePath": "/app/input/employees.xlsx"
  }'
```

### Check System Status

```bash
curl -X GET http://localhost:8080/api/automation/status
```

## 📄 Excel File Format

The system expects Excel files with the following structure:

| Column | Description | Format | Example |
|--------|-------------|--------|---------|
| A | Employee ID | Letter + 8 digits + Letter | A12345678B |
| B | Days Worked | Integer | 22 |
| C | Wage | Integer | 50000 |

### Validation Rules

- Employee ID must follow Albanian ID format: `[A-Z]\d{8}[A-Z]`
- Days Worked must be a non-negative integer
- Wage must be a non-negative integer
- No duplicate Employee IDs allowed

### Sample Excel File

```
| Employee ID | Days Worked | Wage    |
|-------------|-------------|---------|
| A12345678B  | 22          | 50000   |
| C87654321D  | 20          | 45000   |
```

## 📚 Documentation

For detailed documentation, see:
- [API Documentation](docs/api-documentation.md) - Complete API reference
- [Deployment Guide](docs/deployment-guide.md) - Step-by-step deployment instructions

## 🔍 Monitoring & Logging

### Application Logs

Logs are written to both console and file:
- Console: Structured logging with colors
- File: `./logs/e-filing-automation.log` (50MB max, 30 days retention)

### Health Monitoring

The application includes Spring Boot Actuator for monitoring:
- Health checks: `/api/actuator/health`
- Application info: `/api/actuator/info`
- Metrics: `/api/actuator/metrics`

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Test Coverage
```bash
mvn jacoco:report
```

## 🔄 CI/CD Pipeline

The application includes support for CI/CD with GitHub Actions:

```yaml
# .github/workflows/ci.yml
name: CI/CD Pipeline
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
      - name: Run tests
        run: mvn clean verify
```

## 🚀 Deployment

### Production Deployment

1. **Environment Variables**
   ```bash
   export EFILING_USERNAME=your_username
   export EFILING_PASSWORD=your_password
   export SPRING_PROFILES_ACTIVE=production
   ```

2. **Docker Compose**
   ```yaml
   version: '3.8'
   services:
     e-filing-automation:
       build: .
       ports:
         - "8080:8080"
       environment:
         - EFILING_USERNAME=${EFILING_USERNAME}
         - EFILING_PASSWORD=${EFILING_PASSWORD}
         - SPRING_PROFILES_ACTIVE=production
       volumes:
         - ./input:/app/input
         - ./output:/app/output
         - ./logs:/app/logs
       restart: unless-stopped
   ```

### Kubernetes Deployment

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: e-filing-automation
spec:
  replicas: 1
  selector:
    matchLabels:
      app: e-filing-automation
  template:
    metadata:
      labels:
        app: e-filing-automation
    spec:
      containers:
      - name: e-filing-automation
        image: e-filing-automation:latest
        ports:
        - containerPort: 8080
        env:
        - name: EFILING_USERNAME
          valueFrom:
            secretKeyRef:
              name: e-filing-secrets
              key: username
        - name: EFILING_PASSWORD
          valueFrom:
            secretKeyRef:
              name: e-filing-secrets
              key: password
```

## 🛡️ Security Considerations

- **Credentials**: Store credentials in environment variables or secret management systems
- **HTTPS**: Use HTTPS in production environments
- **Network**: Restrict network access to required domains only
- **Docker**: Run containers as non-root user
- **Input Validation**: All inputs are validated before processing

## 🔧 Troubleshooting

### Common Issues

1. **Chrome Driver Issues**
   ```bash
   # Update ChromeDriver
   webdrivermanager update
   ```

2. **Memory Issues**
   ```bash
   # Increase heap size
   export JAVA_OPTS="-Xmx4g -Xms2g"
   ```

3. **Permission Issues**
   ```bash
   # Fix file permissions
   chmod -R 755 ./input ./output ./processed
   ```

### Debug Mode

Enable debug logging:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=development -Dlogging.level.com.efiling=DEBUG
```

## 📈 Performance Optimization

- **Batch Processing**: Processes multiple employees in a single session
- **Connection Pooling**: Reuses WebDriver instances when possible
- **Async Processing**: Supports asynchronous processing for large files
- **Retry Logic**: Automatic retry for failed submissions

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Team

- **Backend Architect**: Drini Telharaj
- **DevOps Engineer**: Drini Telharaj
