# API Documentation

## Overview

This document provides a complete reference for all API endpoints in the User Service.

## Base URL

```
http://localhost:8080
```

## Authentication

Most endpoints require authentication. Include the JWT token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

---

## Endpoints

### Authentication

#### POST /api/auth/login

Authenticate user and receive JWT token.

**Request:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Success Response (200):**
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "user": {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com",
      "fullName": "John Doe"
    }
  }
}
```

**Error Codes:**
- `AUTH_008` - User not found
- `AUTH_009` - Invalid password
- `AUTH_010` - Account not activated
- `AUTH_011` - Account locked

See [Login Flow Guide](../authentication/login-flow.md) for details.

---

### Users

#### GET /api/users

Get all users (requires authentication).

**Response:**
```json
[
  {
    "id": 1,
    "username": "john_doe",
    "email": "john@example.com",
    "fullName": "John Doe",
    "active": true
  }
]
```

#### POST /api/users

Create a new user.

**Request:**
```json
{
  "username": "new_user",
  "email": "new@example.com",
  "password": "password123",
  "fullName": "New User"
}
```

#### GET /api/users/{id}

Get user by ID.

#### PUT /api/users/{id}

Update user.

#### DELETE /api/users/{id}

Delete user.

---

### Demo Endpoints

#### GET /api/demo/public

Public endpoint (no authentication required).

#### GET /api/demo/authenticated

Requires authentication.

#### GET /api/demo/admin

Requires ADMIN role.

#### GET /api/demo/read

Requires READ permission.

#### GET /api/demo/write

Requires WRITE permission.

---

## Response Format

All responses follow a standardized format:

### Success Response
```json
{
  "success": true,
  "timestamp": "2025-12-07T10:00:00",
  "data": { /* response data */ },
  "message": "Operation successful"
}
```

### Error Response
```json
{
  "success": false,
  "timestamp": "2025-12-07T10:00:00",
  "error": {
    "code": "ERROR_CODE",
    "message": "Error message",
    "details": "Detailed information",
    "status": 400,
    "path": "/api/endpoint",
    "method": "POST"
  }
}
```

See [Error Handling Guide](error-handling.md) for complete error code reference.

---

## Interactive Documentation

For interactive API testing, visit:

**Swagger UI**: http://localhost:8080/swagger-ui.html

---

## Related Documentation

- [Error Handling Guide](error-handling.md)
- [Authentication Guide](../authentication/README.md)
- [Response Format Details](response-format.md)
