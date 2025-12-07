# Project Structure

## Overview

This document explains the organization of the User Service codebase.

## Directory Structure

```
user-service/
├── src/
│   ├── main/
│   │   ├── java/com/datn/servicesv2/
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── controller/          # REST API controllers
│   │   │   ├── dto/                # Data Transfer Objects
│   │   │   ├── exception/          # Custom exceptions
│   │   │   ├── model/              # JPA entities
│   │   │   ├── repository/         # Data access layer
│   │   │   ├── security/           # Security components
│   │   │   ├── service/            # Business logic
│   │   │   └── util/               # Utility classes
│   │   └── resources/
│   │       ├── application.yml     # Application configuration
│   │       └── static/             # Static resources
│   └── test/                       # Test files
├── docs/                           # Documentation
│   ├── api/                       # API documentation
│   ├── authentication/            # Auth guides
│   ├── configuration/             # Config guides
│   └── development/               # Dev guides
├── examples/                       # Code examples
├── scripts/                        # Utility scripts
├── .env.example                    # Environment template
├── pom.xml                        # Maven configuration
└── README.md                      # Project overview
```

## Package Details

### config/
Configuration classes for the application.

**Files:**
- `SecurityConfig.java` - Spring Security configuration
- `OpenApiConfig.java` - Swagger/OpenAPI setup
- `KafkaConfig.java` - Kafka configuration
- `DotenvConfig.java` - Environment variable loading

### controller/
REST API endpoints.

**Files:**
- `AuthController.java` - Authentication endpoints
- `UserController.java` - User CRUD operations
- `DemoController.java` - Demo/testing endpoints

**Pattern:**
```java
@RestController
@RequestMapping("/api/resource")
public class ResourceController {
    // Endpoints
}
```

### dto/
Data Transfer Objects for API contracts.

**Files:**
- `LoginRequest.java`, `LoginResponse.java` - Auth DTOs
- `UserRequest.java`, `UserResponse.java` - User DTOs
- `ApiResponse.java` - Generic success wrapper
- `ErrorCode.java` - Error code enum
- `UserInfo.java` - User information DTO

**Pattern:**
```java
@Data
@Builder
public class ResourceResponse {
    private Long id;
    private String name;
    // fields
}
```

### exception/
Custom exception classes and error handling.

**Files:**
- `BaseException.java` - Base exception class
- `AuthorizationException.java` - 403 errors
- `ResourceNotFoundException.java` - 404 errors
- `ValidationException.java` - 400 validation errors
- `BusinessException.java` - Business logic errors
- `ErrorResponse.java` - Error response structure
- `GlobalExceptionHandler.java` - Global exception handler

**Hierarchy:**
```
RuntimeException
  └── BaseException
        ├── AuthorizationException
        ├── ResourceNotFoundException
        ├── ValidationException
        └── BusinessException
```

### model/
JPA entities (database models).

**Files:**
- `User.java` - User entity

**Pattern:**
```java
@Entity
@Table(name = "users")
@Data
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // fields
}
```

### repository/
Data access layer (Spring Data JPA).

**Files:**
- `UserRepository.java` - User data access

**Pattern:**
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
```

### security/
Authentication and authorization components.

**Structure:**
```
security/
├── config/
│   └── AuthHeaderProperties.java
├── filter/
│   └── MultiStrategyAuthenticationFilter.java
├── strategy/
│   ├── HeaderPermissionAuthenticationStrategy.java
│   └── TokenAuthenticationStrategy.java
├── AuthenticationException.java
├── AuthenticationStrategy.java
└── UserAuthenticationDetails.java
```

**Key Components:**
- **AuthenticationStrategy** - Interface for auth strategies
- **MultiStrategyAuthenticationFilter** - Filter that uses strategies
- **UserAuthenticationDetails** - User authentication information

### service/
Business logic layer.

**Files:**
- `AuthService.java`, `AuthServiceImpl.java` - Authentication logic
- `UserService.java` - User business logic
- `KafkaProducerService.java`, `KafkaConsumerService.java` - Messaging

**Pattern:**
```java
@Service
@RequiredArgsConstructor
public class ResourceService {
    private final ResourceRepository repository;
    
    @Transactional
    public ResourceResponse create(ResourceRequest request) {
        // Business logic
    }
}
```

### util/
Utility classes.

**Files:**
- `JwtUtil.java` - JWT token operations

## Design Patterns

### Layered Architecture
```
Controller → Service → Repository → Database
```

### Strategy Pattern
Used for authentication strategies:
```java
interface AuthenticationStrategy {
    boolean canAuthenticate(HttpServletRequest request);
    Authentication authenticate(HttpServletRequest request);
}
```

### Builder Pattern
Used extensively with Lombok:
```java
User user = User.builder()
    .username("john")
    .email("john@example.com")
    .build();
```

### DTO Pattern
Separation of API contracts from domain models:
```
UserRequest (API) → User (Domain) → UserResponse (API)
```

## Naming Conventions

### Classes
- **Controllers**: `*Controller.java`
- **Services**: `*Service.java`, `*ServiceImpl.java`
- **Repositories**: `*Repository.java`
- **DTOs**: `*Request.java`, `*Response.java`
- **Exceptions**: `*Exception.java`
- **Config**: `*Config.java`

### Methods
- **CRUD**: `create()`, `get*()`, `update()`, `delete()`
- **Queries**: `findBy*()`, `existsBy*()`
- **Validation**: `validate*()`, `check*()`
- **Conversion**: `mapTo*()`, `convertTo*()`

## Dependencies

### Core
- Spring Boot 3.2+
- Spring Data JPA
- Spring Security
- Spring Kafka

### Utilities
- Lombok - Reduce boilerplate
- jjwt - JWT implementation
- dotenv-java - Environment variables

### Documentation
- SpringDoc OpenAPI - API documentation

### Testing
- JUnit 5
- Mockito
- Spring Boot Test

## Configuration Files

### application.yml
Main Spring Boot configuration:
```yaml
spring:
  datasource:
    url: ${DB_URL}
  jpa:
    hibernate:
      ddl-auto: update
```

### .env
Environment-specific configuration:
```env
DB_HOST=localhost
JWT_SECRET=your-secret
```

### pom.xml
Maven dependencies and build configuration.

## Related Documentation

- [Getting Started](getting-started.md)
- [Coding Standards](../CONTRIBUTING.md#-coding-standards)
- [Architecture Overview](architecture.md)
