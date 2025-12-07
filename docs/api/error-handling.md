# Error Handling Guide

## Tổng quan

Hệ thống xử lý lỗi toàn cục với định dạng response chuẩn hóa cho cả success và error cases.

## Response Format

### Success Response

```json
{
  "success": true,
  "timestamp": "2025-12-07T09:38:52.123",
  "data": {
    // actual response data
  },
  "message": "Operation successful"
}
```

### Error Response

```json
{
  "success": false,
  "timestamp": "2025-12-07T09:38:52.123",
  "error": {
    "code": "AUTH_001",
    "message": "Authentication required",
    "details": "No authentication headers found",
    "status": 401,
    "path": "/api/users",
    "method": "GET"
  }
}
```

## Error Codes Reference

### Authentication Errors (AUTH_xxx)

| Code | Message | HTTP Status | Description |
|------|---------|-------------|-------------|
| AUTH_001 | Authentication required | 401 | No authentication provided |
| AUTH_002 | Invalid credentials | 401 | Wrong username/password |
| AUTH_003 | Invalid token | 401 | Token format is invalid |
| AUTH_004 | Token expired | 401 | Token has expired |
| AUTH_005 | Missing authentication headers | 401 | Required headers not present |
| AUTH_006 | Invalid authentication strategy | 401 | Strategy cannot handle request |
| AUTH_007 | Authentication failed | 401 | General authentication failure |

### Authorization Errors (AUTHZ_xxx)

| Code | Message | HTTP Status | Description |
|------|---------|-------------|-------------|
| AUTHZ_001 | Access denied | 403 | User doesn't have access |
| AUTHZ_002 | Insufficient permissions | 403 | Missing required permission |
| AUTHZ_003 | Insufficient roles | 403 | Missing required role |
| AUTHZ_004 | Resource access forbidden | 403 | Cannot access this resource |

### Validation Errors (VAL_xxx)

| Code | Message | HTTP Status | Description |
|------|---------|-------------|-------------|
| VAL_001 | Validation failed | 400 | Input validation failed |
| VAL_002 | Invalid input format | 400 | Wrong format |
| VAL_003 | Required field missing | 400 | Missing required field |
| VAL_004 | Invalid field value | 400 | Field value is invalid |
| VAL_005 | Field length exceeded | 400 | Value too long |

### Resource Errors (RES_xxx)

| Code | Message | HTTP Status | Description |
|------|---------|-------------|-------------|
| RES_001 | Resource not found | 404 | Resource doesn't exist |
| RES_002 | Resource already exists | 409 | Duplicate resource |
| RES_003 | Resource conflict | 409 | Conflict with existing resource |
| RES_004 | Resource deleted | 410 | Resource was deleted |

### System Errors (SYS_xxx)

| Code | Message | HTTP Status | Description |
|------|---------|-------------|-------------|
| SYS_001 | Internal server error | 500 | Unexpected error |
| SYS_002 | Service unavailable | 503 | Service is down |
| SYS_003 | Database error | 500 | Database operation failed |
| SYS_004 | External service error | 502 | External API failed |
| SYS_005 | Configuration error | 500 | Invalid configuration |

## Using Custom Exceptions

### Throw Authorization Exception

```java
// Simple
throw new AuthorizationException(ErrorCode.AUTHZ_001);

// With message
throw new AuthorizationException(ErrorCode.AUTHZ_002, "Admin role required");

// With details
throw new AuthorizationException(
    ErrorCode.AUTHZ_002,
    "Insufficient permissions",
    "Required permission: DELETE_USER"
);

// Using factory methods
throw AuthorizationException.insufficientPermissions("DELETE_USER");
throw AuthorizationException.insufficientRoles("ADMIN");
```

### Throw Resource Not Found Exception

```java
// Using factory method
throw ResourceNotFoundException.user(userId);

// Generic resource
throw ResourceNotFoundException.resource("Product", productId);

// Custom
throw new ResourceNotFoundException(
    ErrorCode.RES_001,
    "User not found",
    "User with ID " + userId + " does not exist"
);
```

### Throw Validation Exception

```java
// Using factory methods
throw ValidationException.requiredField("username");
throw ValidationException.invalidValue("email", "Invalid email format");

// Custom
throw new ValidationException(
    ErrorCode.VAL_001,
    "Validation failed",
    "Username must be at least 3 characters"
);
```

### Throw Business Exception

```java
throw new BusinessException(
    ErrorCode.RES_003,
    "Insufficient balance",
    "Current balance: $10, Required: $50"
);
```

## Using ApiResponse for Success

### In Controllers

```java
@GetMapping("/users/{id}")
public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long id) {
    User user = userService.findById(id);
    return ResponseEntity.ok(ApiResponse.success(user));
}

// With custom message
@PostMapping("/users")
public ResponseEntity<ApiResponse<User>> createUser(@RequestBody UserRequest request) {
    User user = userService.create(request);
    return ResponseEntity.ok(ApiResponse.success(user, "User created successfully"));
}

// Message only (no data)
@DeleteMapping("/users/{id}")
public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
    userService.delete(id);
    return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
}
```

## Examples

### Example 1: Authentication Error

**Request:**
```bash
curl http://localhost:8080/api/demo/authenticated
```

**Response (401):**
```json
{
  "success": false,
  "timestamp": "2025-12-07T09:38:52.123",
  "error": {
    "code": "AUTH_007",
    "message": "Authentication failed",
    "details": "No authentication strategy could handle the request",
    "status": 401,
    "path": "/api/demo/authenticated",
    "method": "GET"
  }
}
```

### Example 2: Authorization Error

**Request:**
```bash
curl http://localhost:8080/api/demo/admin \
  -H "X-User-Id: 1" \
  -H "X-User-Name: user" \
  -H "X-User-Roles: USER"
```

**Response (403):**
```json
{
  "success": false,
  "timestamp": "2025-12-07T09:38:52.123",
  "error": {
    "code": "AUTHZ_001",
    "message": "Access denied",
    "details": "User does not have required role: ADMIN",
    "status": 403,
    "path": "/api/demo/admin",
    "method": "GET"
  }
}
```

### Example 3: Validation Error

**Request:**
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username": "", "email": "invalid"}'
```

**Response (400):**
```json
{
  "success": false,
  "timestamp": "2025-12-07T09:38:52.123",
  "error": {
    "code": "VAL_001",
    "message": "Validation failed",
    "status": 400,
    "path": "/api/users",
    "method": "POST",
    "validationErrors": {
      "username": "Username is required",
      "email": "Email format is invalid"
    }
  }
}
```

### Example 4: Resource Not Found

**Request:**
```bash
curl http://localhost:8080/api/users/999999
```

**Response (404):**
```json
{
  "success": false,
  "timestamp": "2025-12-07T09:38:52.123",
  "error": {
    "code": "RES_001",
    "message": "User not found",
    "details": "User with ID 999999 does not exist",
    "status": 404,
    "path": "/api/users/999999",
    "method": "GET"
  }
}
```

### Example 5: Success Response

**Request:**
```bash
curl http://localhost:8080/api/demo/public
```

**Response (200):**
```json
{
  "success": true,
  "timestamp": "2025-12-07T09:38:52.123",
  "data": {
    "message": "This is a public endpoint",
    "authenticated": false
  },
  "message": "Public endpoint accessed"
}
```

## Best Practices

### 1. Always Use Appropriate Error Codes

```java
// Good
throw new ResourceNotFoundException(ErrorCode.RES_001, "User not found");

// Bad
throw new RuntimeException("User not found");
```

### 2. Provide Helpful Error Messages

```java
// Good
throw ValidationException.invalidValue("email", "Must be a valid email address");

// Bad
throw new ValidationException(ErrorCode.VAL_004, "Invalid");
```

### 3. Include Details for Debugging

```java
// Good
throw new BusinessException(
    ErrorCode.RES_003,
    "Insufficient balance",
    "Current: $" + balance + ", Required: $" + amount
);

// Bad
throw new BusinessException(ErrorCode.RES_003, "Error");
```

### 4. Use Factory Methods When Available

```java
// Good
throw ResourceNotFoundException.user(userId);
throw AuthorizationException.insufficientPermissions("DELETE");

// Acceptable
throw new ResourceNotFoundException(ErrorCode.RES_001, "User not found");
```

### 5. Wrap Responses Consistently

```java
// Good
return ResponseEntity.ok(ApiResponse.success(data, "Success"));

// Bad (inconsistent)
return ResponseEntity.ok(data);
```

## Testing Error Responses

### Test Authentication Error
```bash
curl -v http://localhost:8080/api/demo/authenticated
# Expect: 401 with AUTH_007
```

### Test Authorization Error
```bash
curl -v http://localhost:8080/api/demo/admin \
  -H "X-User-Id: 1" \
  -H "X-User-Name: user" \
  -H "X-User-Roles: USER"
# Expect: 403 with AUTHZ_001
```

### Test Success Response
```bash
curl -v http://localhost:8080/api/demo/public
# Expect: 200 with success: true
```

## Troubleshooting

### Issue: Error code not appearing in response

**Solution**: Make sure you're throwing a custom exception that extends `BaseException`.

### Issue: Validation errors not showing field details

**Solution**: Use `@Valid` annotation on request body and ensure fields have validation annotations.

### Issue: Generic error message instead of custom

**Solution**: Check that `GlobalExceptionHandler` has a handler for your exception type.

## Related Documentation

- [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md) - Authentication system
- [API Documentation](http://localhost:8080/swagger-ui.html) - Swagger UI

## Summary

✅ Standardized error codes for all error types  
✅ Consistent response format for success and errors  
✅ Custom exceptions for different scenarios  
✅ Global exception handler catches all errors  
✅ Easy to use factory methods  
✅ Comprehensive error details for debugging  
