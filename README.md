# Spring Boot User Service Template

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2+-green.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> A production-ready Spring Boot microservice template with JWT authentication, multi-strategy auth, comprehensive error handling, and standardized API responses.

## ✨ Features

### 🔐 Authentication & Security
- **Multi-Strategy Authentication** - Support for both header-based and JWT token authentication
- **JWT Implementation** - Industry-standard JWT with jjwt library
- **Configurable Headers** - Customize authentication headers via environment variables
- **BCrypt Password Hashing** - Secure password storage
- **Method-Level Security** - Fine-grained access control with `@PreAuthorize`

### 🎯 Error Handling
- **Standardized Error Codes** - Unique codes for each error scenario (AUTH_008, VAL_001, etc.)
- **Global Exception Handler** - Centralized error handling
- **Consistent Response Format** - Uniform JSON structure for success and errors
- **Custom Exceptions** - Type-safe exception hierarchy

### 🚀 API Features
- **RESTful Design** - Clean, resource-oriented endpoints
- **DTO Pattern** - Separation of API contracts from domain models
- **Response Wrapping** - Consistent `ApiResponse<T>` wrapper
- **OpenAPI/Swagger** - Interactive API documentation
- **Validation** - Request validation with Bean Validation

### 🏗️ Architecture
- **Layered Architecture** - Controller → Service → Repository
- **Dependency Injection** - Spring's IoC container
- **Transaction Management** - Declarative transactions
- **Event-Driven** - Kafka integration for async messaging

### ⚙️ Configuration
- **Environment Variables** - 12-factor app configuration
- **Type-Safe Properties** - `@ConfigurationProperties` classes
- **Profile Support** - Dev, staging, production profiles
- **Externalized Config** - `.env` file support

## 📋 Table of Contents

- [Quick Start](#-quick-start)
- [Documentation](#-documentation)
- [API Endpoints](#-api-endpoints)
- [Configuration](#-configuration)
- [Development](#-development)
- [Testing](#-testing)
- [Deployment](#-deployment)
- [Contributing](#-contributing)

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- SQL Server (or modify for your database)
- Kafka (optional, for event streaming)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd user-service
   ```

2. **Configure environment variables**
   ```bash
   cp .env.example .env
   # Edit .env with your configuration
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the API**
   - API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API Docs: http://localhost:8080/api-docs

### First API Call

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "password123"
  }'

# Response
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "user": {
      "id": 1,
      "username": "admin",
      "email": "admin@example.com"
    }
  }
}
```

## 📚 Documentation

### Core Guides

| Guide | Description |
|-------|-------------|
| [Authentication Guide](docs/authentication/README.md) | Complete authentication system overview |
| [JWT Implementation](docs/authentication/jwt-implementation.md) | JWT token generation and validation |
| [Login Flow](docs/authentication/login-flow.md) | Login endpoint with detailed error codes |
| [Error Handling](docs/api/error-handling.md) | Error codes and exception handling |
| [API Reference](docs/api/README.md) | Complete API documentation |

### Configuration

| Guide | Description |
|-------|-------------|
| [Environment Variables](docs/configuration/environment-variables.md) | All configuration options |
| [Authentication Headers](docs/configuration/auth-headers.md) | Customize authentication headers |
| [Database Setup](docs/configuration/database.md) | Database configuration |

### Development

| Guide | Description |
|-------|-------------|
| [Getting Started](docs/development/getting-started.md) | Development setup |
| [Project Structure](docs/development/project-structure.md) | Code organization |
| [Testing Guide](docs/development/testing.md) | Testing strategies |

## 🔌 API Endpoints

### Authentication

```
POST   /api/auth/login          # User login
POST   /api/auth/refresh        # Refresh token (TODO)
```

### Users

```
GET    /api/users               # List all users
POST   /api/users               # Create user
GET    /api/users/{id}          # Get user by ID
PUT    /api/users/{id}          # Update user
DELETE /api/users/{id}          # Delete user
```

### Demo Endpoints

```
GET    /api/demo/public         # Public endpoint (no auth)
GET    /api/demo/authenticated  # Requires authentication
GET    /api/demo/admin          # Requires ADMIN role
GET    /api/demo/read           # Requires READ permission
GET    /api/demo/write          # Requires WRITE permission
```

See [API Documentation](docs/api/README.md) for complete details.

## ⚙️ Configuration

### Environment Variables

```env
# Database
DB_HOST=localhost
DB_PORT=1433
DB_NAME=user_service_db
DB_USERNAME=sa
DB_PASSWORD=YourPassword123

# JWT
JWT_SECRET=your-secret-key-minimum-256-bits
JWT_EXPIRATION=3600

# Authentication Headers (optional)
AUTH_HEADER_USER_ID=X-User-Id
AUTH_HEADER_USERNAME=X-User-Name
```

See [.env.example](.env.example) for all options.

### Application Profiles

```bash
# Development
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## 🛠️ Development

### Project Structure

```
src/main/java/com/datn/servicesv2/
├── config/              # Configuration classes
├── controller/          # REST controllers
├── dto/                # Data Transfer Objects
├── exception/          # Custom exceptions
├── model/              # JPA entities
├── repository/         # Data access layer
├── security/           # Authentication & authorization
├── service/            # Business logic
└── util/               # Utility classes

docs/                   # Documentation
examples/               # Code examples
scripts/                # Utility scripts
```

### Code Style

- Follow Java naming conventions
- Use Lombok to reduce boilerplate
- Write meaningful commit messages
- Add Javadoc for public APIs

### Running Tests

```bash
# Unit tests
mvn test

# Integration tests
mvn verify

# With coverage
mvn clean test jacoco:report
```

## 🧪 Testing

### Manual Testing

Use the provided test scripts:

```bash
# Windows
.\scripts\test-authentication.bat

# Linux/Mac
./scripts/test-authentication.sh
```

### Postman Collection

Import `examples/postman-collection.json` for ready-to-use API requests.

## 🚢 Deployment

### Docker

```bash
# Build image
docker build -t user-service:latest .

# Run container
docker run -p 8080:8080 \
  -e DB_HOST=host.docker.internal \
  -e JWT_SECRET=your-secret \
  user-service:latest
```

### Production Checklist

- [ ] Set strong JWT_SECRET (256+ bits)
- [ ] Enable HTTPS
- [ ] Configure database connection pooling
- [ ] Set up monitoring (Prometheus, Grafana)
- [ ] Configure logging (ELK stack)
- [ ] Enable rate limiting
- [ ] Set up backup strategy
- [ ] Configure CORS properly

## 🤝 Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) for details.

### Development Workflow

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Spring Boot team for the amazing framework
- jjwt library for JWT implementation
- All contributors who helped improve this template

## 📞 Support

- 📧 Email: support@example.com
- 💬 Issues: [GitHub Issues](https://github.com/your-repo/issues)
- 📖 Documentation: [Full Docs](docs/README.md)

---

**Made with ❤️ for the Spring Boot community**
