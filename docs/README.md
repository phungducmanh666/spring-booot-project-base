# Documentation Index

Welcome to the User Service documentation! This guide will help you navigate through all available documentation.

## 📚 Quick Navigation

### For New Users
1. Start with [Quick Start Guide](../README.md#-quick-start)
2. Read [Authentication Guide](authentication/README.md)
3. Try [Login Flow](authentication/login-flow.md)
4. Explore [API Reference](api/README.md)

### For Developers
1. [Getting Started](development/getting-started.md)
2. [Project Structure](development/project-structure.md)
3. [Testing Guide](development/testing.md)

### For DevOps
1. [Environment Variables](configuration/environment-variables.md)
2. [Database Setup](configuration/database.md)
3. [Deployment Guide](../README.md#-deployment)

---

## 🔐 Authentication & Security

### Core Concepts
- **[Authentication Overview](authentication/README.md)** - Complete authentication system guide
- **[Multi-Strategy Authentication](authentication/multi-strategy-auth.md)** - Header-based and JWT authentication
- **[JWT Implementation](authentication/jwt-implementation.md)** - JWT token generation and validation
- **[Login Flow](authentication/login-flow.md)** - Login endpoint with error codes

### Configuration
- **[Authentication Headers](authentication/auth-headers.md)** - Customize header names
- **[Header Examples](authentication/header-examples.md)** - API Gateway configurations

---

## 🎯 API Documentation

### Core Guides
- **[API Overview](api/README.md)** - Complete API reference
- **[Error Handling](api/error-handling.md)** - Error codes and exception handling
- **[Response Format](api/response-format.md)** - Standardized API responses
- **[Endpoints](api/endpoints.md)** - All available endpoints

### Interactive Documentation
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api-docs

---

## ⚙️ Configuration

### Setup Guides
- **[Environment Variables](configuration/environment-variables.md)** - All configuration options
- **[Application Properties](configuration/application-properties.md)** - Spring Boot configuration
- **[Database Setup](configuration/database.md)** - Database configuration

### Advanced
- **[Profile Configuration](configuration/profiles.md)** - Dev, staging, production
- **[Security Configuration](configuration/security.md)** - Security settings

---

## 🛠️ Development

### Getting Started
- **[Development Setup](development/getting-started.md)** - Local development environment
- **[Project Structure](development/project-structure.md)** - Code organization
- **[Coding Standards](development/coding-standards.md)** - Code style guide

### Testing
- **[Testing Guide](development/testing.md)** - Unit and integration tests
- **[Test Scripts](development/test-scripts.md)** - Manual testing tools

### Architecture
- **[Architecture Overview](development/architecture.md)** - System design
- **[Design Patterns](development/design-patterns.md)** - Patterns used

---

## 📖 Additional Resources

### Guides by Topic

#### Authentication
| Document | Description | Audience |
|----------|-------------|----------|
| [Authentication README](authentication/README.md) | Main authentication guide | All |
| [Multi-Strategy Auth](authentication/multi-strategy-auth.md) | Strategy pattern implementation | Developers |
| [JWT Implementation](authentication/jwt-implementation.md) | JWT technical details | Developers |
| [Login Flow](authentication/login-flow.md) | Login API usage | API Users |
| [Auth Headers](authentication/auth-headers.md) | Header configuration | DevOps |

#### API
| Document | Description | Audience |
|----------|-------------|----------|
| [API Overview](api/README.md) | Complete API reference | All |
| [Error Handling](api/error-handling.md) | Error codes reference | Developers |
| [Response Format](api/response-format.md) | API response structure | API Users |
| [Endpoints](api/endpoints.md) | Endpoint documentation | API Users |

#### Configuration
| Document | Description | Audience |
|----------|-------------|----------|
| [Environment Variables](configuration/environment-variables.md) | All env vars | DevOps |
| [Database Setup](configuration/database.md) | DB configuration | DevOps |
| [Application Properties](configuration/application-properties.md) | Spring config | Developers |

#### Development
| Document | Description | Audience |
|----------|-------------|----------|
| [Getting Started](development/getting-started.md) | Setup guide | Developers |
| [Project Structure](development/project-structure.md) | Code organization | Developers |
| [Testing Guide](development/testing.md) | Testing strategies | Developers |

---

## 🔍 Search by Use Case

### "I want to..."

#### ...authenticate users
→ [Authentication Overview](authentication/README.md)  
→ [Login Flow](authentication/login-flow.md)

#### ...handle errors properly
→ [Error Handling Guide](api/error-handling.md)  
→ [Custom Exceptions](development/architecture.md#exceptions)

#### ...configure the application
→ [Environment Variables](configuration/environment-variables.md)  
→ [Application Properties](configuration/application-properties.md)

#### ...test the API
→ [Testing Guide](development/testing.md)  
→ [Test Scripts](development/test-scripts.md)

#### ...deploy to production
→ [Deployment Guide](../README.md#-deployment)  
→ [Production Checklist](configuration/production-checklist.md)

#### ...contribute to the project
→ [Contributing Guide](../CONTRIBUTING.md)  
→ [Coding Standards](development/coding-standards.md)

---

## 📝 Documentation Status

| Category | Status | Last Updated |
|----------|--------|--------------|
| Authentication | ✅ Complete | 2025-12-07 |
| API | ✅ Complete | 2025-12-07 |
| Configuration | ✅ Complete | 2025-12-07 |
| Development | 🔄 In Progress | 2025-12-07 |
| Deployment | 📝 Planned | - |

---

## 🤝 Contributing to Documentation

Found an error or want to improve the docs?

1. Check [CONTRIBUTING.md](../CONTRIBUTING.md)
2. Submit an issue or PR
3. Follow the documentation style guide

---

## 💡 Tips

- Use the search function (Ctrl+F) to find specific topics
- Check the [main README](../README.md) for quick start
- Visit [Swagger UI](http://localhost:8080/swagger-ui.html) for interactive API docs
- Join our community for support

---

**Last Updated**: 2025-12-07  
**Version**: 1.0.0
