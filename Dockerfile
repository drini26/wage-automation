# Multi-stage build for E-Filing Automation Application
# This creates a production-ready Docker image with minimal size and security considerations

# Build stage
FROM maven:3.9.4-eclipse-temurin-17 AS build

# Set working directory
WORKDIR /app

# Copy pom.xml first for better Docker layer caching
COPY pom.xml .

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests

# Production stage
FROM eclipse-temurin:17-jre-alpine

# Install required dependencies for Selenium
RUN apk update && apk add --no-cache \
    wget \
    gnupg \
    unzip \
    curl \
    xvfb \
    chromium \
    chromium-chromedriver

# Create application user for security
RUN addgroup -S appuser && adduser -S -G appuser appuser

# Set working directory
WORKDIR /app

# Copy the built JAR from build stage
COPY --from=build /app/target/e-filing-automation-1.0.0.jar app.jar

# Create necessary directories
RUN mkdir -p /app/input /app/output /app/processed /app/logs && \
    chown -R appuser:appuser /app

# Chrome setup for Alpine Linux
ENV CHROME_BIN=/usr/bin/chromium-browser
ENV CHROME_PATH=/usr/bin/chromium-browser

# Set Java options
ENV JAVA_OPTS="-Xmx2g -Xms1g -Djava.security.egd=file:/dev/./urandom"

# Set Spring Boot profile
ENV SPRING_PROFILES_ACTIVE=production

# Expose application port
EXPOSE 8080

# Switch to non-root user
USER appuser

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/actuator/health || exit 1

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
