# Getting Started

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17 or higher** - [Download](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.6+** - [Download](https://maven.apache.org/download.cgi)
- **SQL Server** - Or use H2 for development
- **Git** - [Download](https://git-scm.com/downloads)
- **IDE** - IntelliJ IDEA (recommended) or VS Code

Optional:
- **Docker** - For containerized deployment
- **Kafka** - For event streaming features
- **Postman** - For API testing

## Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd user-service
```

### 2. Configure Environment

Copy the example environment file:

```bash
cp .env.example .env
```

Edit `.env` with your configuration:

```env
# Database
DB_HOST=localhost
DB_PORT=1433
DB_NAME=user_service_db
DB_USERNAME=sa
DB_PASSWORD=YourPassword123

# JWT
JWT_SECRET=your-secret-key-minimum-256-bits-for-security
JWT_EXPIRATION=3600

# Application
SERVER_PORT=8080
```

### 3. Build the Project

```bash
mvn clean install
```

This will:
- Download dependencies
- Compile source code
- Run tests
- Package the application

### 4. Run the Application

```bash
mvn spring-boot:run
```

The application will start on http://localhost:8080

## Verify Installation

### Check Health

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{
  "status": "UP"
}
```

### Access Swagger UI

Open your browser and navigate to:
```
http://localhost:8080/swagger-ui.html
```

### Test Login Endpoint

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password123"
  }'
```

## IDE Setup

### IntelliJ IDEA

1. **Import Project**
   - File → Open → Select `pom.xml`
   - Import as Maven project

2. **Install Lombok Plugin**
   - File → Settings → Plugins
   - Search for "Lombok"
   - Install and restart

3. **Enable Annotation Processing**
   - File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - Check "Enable annotation processing"

4. **Configure Run Configuration**
   - Run → Edit Configurations
   - Add new Spring Boot configuration
   - Main class: `com.datn.servicesv2.ServicesV2Application`
   - Environment variables: Load from `.env`

### VS Code

1. **Install Extensions**
   - Java Extension Pack
   - Spring Boot Extension Pack
   - Lombok Annotations Support

2. **Open Project**
   - File → Open Folder → Select project directory

3. **Configure Java**
   - Set JAVA_HOME in settings
   - Select Java 17+ runtime

## Database Setup

### Option 1: SQL Server

1. **Create Database**
   ```sql
   CREATE DATABASE user_service_db;
   ```

2. **Update .env**
   ```env
   DB_HOST=localhost
   DB_PORT=1433
   DB_NAME=user_service_db
   ```

3. **Run Application**
   - Hibernate will create tables automatically

### Option 2: H2 (Development)

1. **Update application.yml**
   ```yaml
   spring:
     datasource:
       url: jdbc:h2:mem:testdb
       driver-class-name: org.h2.Driver
     h2:
       console:
         enabled: true
   ```

2. **Access H2 Console**
   - http://localhost:8080/h2-console

## Common Issues

### Port Already in Use

```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

Or change port in `.env`:
```env
SERVER_PORT=8081
```

### Database Connection Failed

1. Check database is running
2. Verify credentials in `.env`
3. Check firewall settings
4. Test connection:
   ```bash
   telnet localhost 1433
   ```

### Lombok Not Working

1. Install Lombok plugin in IDE
2. Enable annotation processing
3. Rebuild project:
   ```bash
   mvn clean install
   ```

## Next Steps

1. **Explore the API**
   - [API Documentation](../api/README.md)
   - [Swagger UI](http://localhost:8080/swagger-ui.html)

2. **Learn Authentication**
   - [Authentication Guide](../authentication/README.md)
   - [Login Flow](../authentication/login-flow.md)

3. **Understand the Code**
   - [Project Structure](project-structure.md)
   - [Architecture Overview](architecture.md)

4. **Start Developing**
   - [Coding Standards](../../CONTRIBUTING.md)
   - [Testing Guide](testing.md)

## Quick Reference

### Useful Commands

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Run tests
mvn test

# Package
mvn package

# Skip tests
mvn install -DskipTests

# Run specific test
mvn test -Dtest=UserServiceTest
```

### Important URLs

- Application: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/api-docs
- Actuator: http://localhost:8080/actuator
- H2 Console: http://localhost:8080/h2-console

## Getting Help

- 📖 [Documentation](../README.md)
- 💬 [Discussions](https://github.com/your-repo/discussions)
- 🐛 [Report Issues](https://github.com/your-repo/issues)
- 📧 Email: support@example.com
