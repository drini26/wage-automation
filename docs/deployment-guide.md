# Deployment Guide

## Overview

This guide provides comprehensive instructions for deploying the E-Filing Automation System in various environments, from local development to production Kubernetes clusters.

## Prerequisites

### System Requirements

- **Java**: JDK 17 or higher
- **Maven**: 3.6+ for building
- **Docker**: 20.10+ for containerized deployment
- **Chrome Browser**: Latest stable version for Selenium WebDriver
- **Memory**: Minimum 4GB RAM (8GB recommended for production)
- **Storage**: Minimum 10GB free space

### Network Requirements

- **Outbound HTTPS**: Access to government e-filing portals
- **Chrome Driver**: Automatic download via WebDriverManager
- **Firewall**: Allow outbound connections on ports 80/443

## Environment Configuration

### Required Environment Variables

| Variable | Description | Example | Required |
|----------|-------------|---------|----------|
| `EFILING_USERNAME` | E-filing portal username | `your_username` | Yes |
| `EFILING_PASSWORD` | E-filing portal password | `your_password` | Yes |
| `SPRING_PROFILES_ACTIVE` | Spring profile | `production` | Yes |
| `JAVA_OPTS` | JVM options | `-Xmx4g -Xms2g` | No |

### Optional Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Application port | `8080` |
| `LOGGING_LEVEL` | Log level | `INFO` |
| `CHROME_HEADLESS` | Run Chrome in headless mode | `true` |
| `UPLOAD_DIR` | File upload directory | `./input` |
| `OUTPUT_DIR` | Output directory | `./output` |
| `LOG_DIR` | Log directory | `./logs` |

## Deployment Options

### 1. Local Development

#### Step 1: Clone and Build

```bash
git clone <repository-url>
cd e-filing-automation
mvn clean install
```

#### Step 2: Configure Application

```bash
# Copy configuration template
cp src/main/resources/application.yml src/main/resources/application-dev.yml

# Edit configuration
nano src/main/resources/application-dev.yml
```

#### Step 3: Set Environment Variables

```bash
export EFILING_USERNAME=your_username
export EFILING_PASSWORD=your_password
export SPRING_PROFILES_ACTIVE=development
```

#### Step 4: Run Application

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=development
```

### 2. Docker Deployment

#### Option A: Using Dockerfile

**Step 1: Build Docker Image**

```bash
docker build -t e-filing-automation:latest .
```

**Step 2: Run Container**

```bash
docker run -d \
  --name e-filing-automation \
  -p 8080:8080 \
  -e EFILING_USERNAME=your_username \
  -e EFILING_PASSWORD=your_password \
  -e SPRING_PROFILES_ACTIVE=production \
  -v $(pwd)/input:/app/input \
  -v $(pwd)/output:/app/output \
  -v $(pwd)/logs:/app/logs \
  e-filing-automation:latest
```

#### Option B: Using Docker Compose

**Step 1: Create docker-compose.yml**

```yaml
version: '3.8'

services:
  e-filing-automation:
    build: .
    container_name: e-filing-automation
    ports:
      - "8080:8080"
    environment:
      - EFILING_USERNAME=${EFILING_USERNAME}
      - EFILING_PASSWORD=${EFILING_PASSWORD}
      - SPRING_PROFILES_ACTIVE=production
      - JAVA_OPTS=-Xmx4g -Xms2g
      - CHROME_HEADLESS=true
    volumes:
      - ./input:/app/input
      - ./output:/app/output
      - ./logs:/app/logs
      - chrome-data:/home/chrome/.chrome
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/automation/status"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 40s

volumes:
  chrome-data:
```

**Step 2: Create .env file**

```bash
EFILING_USERNAME=your_username
EFILING_PASSWORD=your_password
```

**Step 3: Deploy**

```bash
docker-compose up -d
```

**Step 4: Verify Deployment**

```bash
# Check container status
docker-compose ps

# View logs
docker-compose logs -f

# Test health endpoint
curl http://localhost:8080/automation/status
```

### 3. Production Deployment

#### Option A: Single Server Deployment

**Step 1: Server Preparation**

```bash
# Update system
sudo apt update && sudo apt upgrade -y

# Install Java 17
sudo apt install openjdk-17-jdk -y

# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Install Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

**Step 2: Application Setup**

```bash
# Create application directory
sudo mkdir -p /opt/e-filing-automation
cd /opt/e-filing-automation

# Clone repository
git clone <repository-url> .

# Create directories
mkdir -p input output logs processed

# Set permissions
sudo chown -R $USER:$USER /opt/e-filing-automation
chmod -R 755 input output logs processed
```

**Step 3: Production Configuration**

Create `docker-compose.prod.yml`:

```yaml
version: '3.8'

services:
  e-filing-automation:
    build: .
    container_name: e-filing-automation-prod
    ports:
      - "8080:8080"
    environment:
      - EFILING_USERNAME=${EFILING_USERNAME}
      - EFILING_PASSWORD=${EFILING_PASSWORD}
      - SPRING_PROFILES_ACTIVE=production
      - JAVA_OPTS=-Xmx8g -Xms4g -XX:+UseG1GC
      - CHROME_HEADLESS=true
      - LOGGING_LEVEL=WARN
    volumes:
      - ./input:/app/input
      - ./output:/app/output
      - ./logs:/app/logs
      - chrome-data:/home/chrome/.chrome
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 8G
          cpus: '4'
        reservations:
          memory: 4G
          cpus: '2'
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/automation/status"]
      interval: 60s
      timeout: 30s
      retries: 5
      start_period: 120s
    logging:
      driver: "json-file"
      options:
        max-size: "100m"
        max-file: "10"

volumes:
  chrome-data:
```

**Step 4: Deploy Application**

```bash
# Create production environment file
cp .env.example .env.prod
nano .env.prod

# Deploy
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d

# Setup log rotation
sudo nano /etc/logrotate.d/e-filing-automation
```

Add to logrotate config:
```
/opt/e-filing-automation/logs/*.log {
    daily
    missingok
    rotate 30
    compress
    delaycompress
    notifempty
    create 644 root root
    postrotate
        docker-compose -f /opt/e-filing-automation/docker-compose.prod.yml restart e-filing-automation
    endscript
}
```

#### Option B: Kubernetes Deployment

**Step 1: Create Namespace**

```yaml
# namespace.yaml
apiVersion: v1
kind: Namespace
metadata:
  name: e-filing-automation
```

**Step 2: Create Secrets**

```yaml
# secrets.yaml
apiVersion: v1
kind: Secret
metadata:
  name: e-filing-secrets
  namespace: e-filing-automation
type: Opaque
data:
  username: <base64-encoded-username>
  password: <base64-encoded-password>
```

**Step 3: Create ConfigMap**

```yaml
# configmap.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: e-filing-config
  namespace: e-filing-automation
data:
  application.yml: |
    spring:
      profiles:
        active: production
    efiling:
      webdriver:
        browser-type: chrome
        headless: true
        chrome-options:
          - "--no-sandbox"
          - "--disable-dev-shm-usage"
          - "--disable-gpu"
          - "--remote-debugging-port=9222"
```

**Step 4: Create Deployment**

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: e-filing-automation
  namespace: e-filing-automation
  labels:
    app: e-filing-automation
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
        - name: SPRING_PROFILES_ACTIVE
          value: "production"
        - name: JAVA_OPTS
          value: "-Xmx4g -Xms2g -XX:+UseG1GC"
        resources:
          requests:
            memory: "2Gi"
            cpu: "1000m"
          limits:
            memory: "8Gi"
            cpu: "4000m"
        volumeMounts:
        - name: config-volume
          mountPath: /app/config
        - name: input-volume
          mountPath: /app/input
        - name: output-volume
          mountPath: /app/output
        - name: logs-volume
          mountPath: /app/logs
        livenessProbe:
          httpGet:
            path: /automation/status
            port: 8080
          initialDelaySeconds: 120
          periodSeconds: 60
          timeoutSeconds: 30
          failureThreshold: 3
        readinessProbe:
          httpGet:
            path: /automation/status
            port: 8080
          initialDelaySeconds: 60
          periodSeconds: 30
          timeoutSeconds: 10
          failureThreshold: 3
      volumes:
      - name: config-volume
        configMap:
          name: e-filing-config
      - name: input-volume
        persistentVolumeClaim:
          claimName: input-pvc
      - name: output-volume
        persistentVolumeClaim:
          claimName: output-pvc
      - name: logs-volume
        persistentVolumeClaim:
          claimName: logs-pvc
```

**Step 5: Create Service**

```yaml
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: e-filing-automation-service
  namespace: e-filing-automation
spec:
  selector:
    app: e-filing-automation
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
  type: ClusterIP
```

**Step 6: Create Ingress**

```yaml
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: e-filing-automation-ingress
  namespace: e-filing-automation
  annotations:
    kubernetes.io/ingress.class: nginx
    cert-manager.io/cluster-issuer: letsencrypt-prod
    nginx.ingress.kubernetes.io/proxy-body-size: "100m"
spec:
  tls:
  - hosts:
    - efiling.yourdomain.com
    secretName: efiling-tls
  rules:
  - host: efiling.yourdomain.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: e-filing-automation-service
            port:
              number: 80
```

**Step 7: Deploy to Kubernetes**

```bash
# Apply all manifests
kubectl apply -f namespace.yaml
kubectl apply -f secrets.yaml
kubectl apply -f configmap.yaml
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml
kubectl apply -f ingress.yaml

# Check deployment status
kubectl get pods -n e-filing-automation
kubectl logs -f deployment/e-filing-automation -n e-filing-automation
```

### 4. Cloud Platform Deployment

#### AWS ECS Deployment

**Step 1: Create ECR Repository**

```bash
aws ecr create-repository --repository-name e-filing-automation --region us-west-2
```

**Step 2: Build and Push Image**

```bash
# Get login token
aws ecr get-login-password --region us-west-2 | docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-west-2.amazonaws.com

# Build and tag
docker build -t e-filing-automation:latest .
docker tag e-filing-automation:latest <account-id>.dkr.ecr.us-west-2.amazonaws.com/e-filing-automation:latest

# Push
docker push <account-id>.dkr.ecr.us-west-2.amazonaws.com/e-filing-automation:latest
```

**Step 3: Create Task Definition**

```json
{
  "family": "e-filing-automation",
  "networkMode": "awsvpc",
  "requiresCompatibilities": ["FARGATE"],
  "cpu": "2048",
  "memory": "4096",
  "executionRoleArn": "arn:aws:iam::<account-id>:role/ecsTaskExecutionRole",
  "taskRoleArn": "arn:aws:iam::<account-id>:role/ecsTaskRole",
  "containerDefinitions": [
    {
      "name": "e-filing-automation",
      "image": "<account-id>.dkr.ecr.us-west-2.amazonaws.com/e-filing-automation:latest",
      "portMappings": [
        {
          "containerPort": 8080,
          "protocol": "tcp"
        }
      ],
      "environment": [
        {
          "name": "SPRING_PROFILES_ACTIVE",
          "value": "production"
        }
      ],
      "secrets": [
        {
          "name": "EFILING_USERNAME",
          "valueFrom": "arn:aws:secretsmanager:us-west-2:<account-id>:secret:e-filing/username"
        },
        {
          "name": "EFILING_PASSWORD",
          "valueFrom": "arn:aws:secretsmanager:us-west-2:<account-id>:secret:e-filing/password"
        }
      ],
      "logConfiguration": {
        "logDriver": "awslogs",
        "options": {
          "awslogs-group": "/ecs/e-filing-automation",
          "awslogs-region": "us-west-2",
          "awslogs-stream-prefix": "ecs"
        }
      }
    }
  ]
}
```

#### Google Cloud Run Deployment

**Step 1: Build and Push to GCR**

```bash
# Build image
gcloud builds submit --tag gcr.io/PROJECT-ID/e-filing-automation

# Deploy to Cloud Run
gcloud run deploy e-filing-automation \
  --image gcr.io/PROJECT-ID/e-filing-automation \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --memory 4Gi \
  --cpu 2 \
  --max-instances 1 \
  --set-env-vars SPRING_PROFILES_ACTIVE=production \
  --set-secrets EFILING_USERNAME=e-filing-username:latest,EFILING_PASSWORD=e-filing-password:latest
```

## Monitoring and Logging

### Application Monitoring

#### Health Checks

```bash
# Application health
curl http://localhost:8080/automation/status

# Spring Boot Actuator
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics
```

#### Log Monitoring

```bash
# View application logs
docker-compose logs -f e-filing-automation

# Kubernetes logs
kubectl logs -f deployment/e-filing-automation -n e-filing-automation

# Filter logs by level
docker-compose logs e-filing-automation | grep ERROR
```

### Performance Monitoring

#### JVM Metrics

Add to `application.yml`:
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

#### Resource Monitoring

```bash
# Container resource usage
docker stats e-filing-automation

# Kubernetes resource usage
kubectl top pods -n e-filing-automation
```

## Security Considerations

### 1. Credential Management

- Use environment variables or secret management systems
- Never commit credentials to version control
- Rotate credentials regularly
- Use strong, unique passwords

### 2. Network Security

- Use HTTPS in production
- Implement firewall rules
- Restrict access to required domains only
- Use VPN for remote access

### 3. Container Security

```bash
# Run as non-root user
# Add to Dockerfile:
RUN groupadd -r appuser && useradd -r -g appuser appuser
USER appuser

# Scan images for vulnerabilities
docker scan e-filing-automation:latest
```

### 4. Application Security

- Enable Spring Security
- Implement rate limiting
- Use input validation
- Enable CSRF protection
- Regular security updates

## Backup and Recovery

### Data Backup

```bash
# Backup input files
tar -czf backup-input-$(date +%Y%m%d).tar.gz input/

# Backup output files
tar -czf backup-output-$(date +%Y%m%d).tar.gz output/

# Backup logs
tar -czf backup-logs-$(date +%Y%m%d).tar.gz logs/
```

### Disaster Recovery

1. **Regular Backups**: Schedule automated backups
2. **Documentation**: Keep deployment documentation updated
3. **Testing**: Regularly test disaster recovery procedures
4. **Monitoring**: Set up alerts for system failures

## Troubleshooting

### Common Issues

#### 1. Chrome Driver Issues

```bash
# Update ChromeDriver
docker exec -it e-filing-automation webdrivermanager update

# Check Chrome version
docker exec -it e-filing-automation google-chrome --version
```

#### 2. Memory Issues

```bash
# Increase heap size
export JAVA_OPTS="-Xmx8g -Xms4g"

# Check memory usage
docker stats e-filing-automation
```

#### 3. Permission Issues

```bash
# Fix file permissions
sudo chown -R 1000:1000 input output logs
chmod -R 755 input output logs
```

#### 4. Network Issues

```bash
# Test connectivity
docker exec -it e-filing-automation curl -I https://efiling-portal.gov

# Check DNS
docker exec -it e-filing-automation nslookup efiling-portal.gov
```

### Debug Mode

Enable debug logging:

```bash
# Set debug profile
export SPRING_PROFILES_ACTIVE=development,debug

# Or in docker-compose.yml
environment:
  - LOGGING_LEVEL=com.efiling=DEBUG
```

## Maintenance

### Regular Tasks

1. **Updates**: Update dependencies and Chrome driver
2. **Log Rotation**: Configure log rotation to prevent disk space issues
3. **Health Checks**: Monitor application health
4. **Performance**: Monitor resource usage and optimize
5. **Security**: Apply security patches

### Scheduled Maintenance

```bash
# Create maintenance script
#!/bin/bash
# maintenance.sh

# Update Chrome driver
docker exec e-filing-automation webdrivermanager update

# Clean old logs
find ./logs -name "*.log" -mtime +30 -delete

# Restart application
docker-compose restart e-filing-automation

# Health check
sleep 30
curl -f http://localhost:8080/automation/status || echo "Health check failed"
```

Add to crontab:
```bash
# Run maintenance weekly on Sunday at 2 AM
0 2 * * 0 /opt/e-filing-automation/maintenance.sh >> /var/log/e-filing-maintenance.log 2>&1
```

## Support

For deployment issues:

1. Check application logs for error messages
2. Verify environment variables and configuration
3. Test network connectivity to e-filing portals
4. Ensure sufficient system resources
5. Review this documentation and troubleshooting section

Contact support team for additional assistance.
