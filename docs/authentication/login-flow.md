# Login Flow Documentation

## Tổng quan

API đăng nhập với error codes chi tiết cho từng trường hợp business logic.

## Endpoint

```
POST /api/auth/login
```

## Request Format

```json
{
  "username": "john_doe",  // or email
  "password": "password123"
}
```

## Response Formats

### ✅ Success (200 OK)

```json
{
  "success": true,
  "timestamp": "2025-12-07T10:15:00",
  "data": {
    "token": "am9objpqb2huQGV4YW1wbGUuY29tOjE3MzM1NDI1MDA6c2lnbmF0dXJl",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "user": {
      "id": 1,
      "username": "john_doe",
      "email": "john@example.com",
      "fullName": "John Doe",
      "active": true,
      "locked": false
    }
  },
  "message": "Login successful"
}
```

### ❌ Error: User Not Found (401)

**Error Code**: `AUTH_008`

```json
{
  "success": false,
  "timestamp": "2025-12-07T10:15:00",
  "error": {
    "code": "AUTH_008",
    "message": "User not found",
    "details": "No user found with username or email: john_doe",
    "status": 401,
    "path": "/api/auth/login",
    "method": "POST"
  }
}
```

### ❌ Error: Invalid Password (401)

**Error Code**: `AUTH_009`

```json
{
  "success": false,
  "timestamp": "2025-12-07T10:15:00",
  "error": {
    "code": "AUTH_009",
    "message": "Invalid credentials",
    "details": "Password does not match",
    "status": 401,
    "path": "/api/auth/login",
    "method": "POST"
  }
}
```

### ❌ Error: Account Not Activated (403)

**Error Code**: `AUTH_010`

```json
{
  "success": false,
  "timestamp": "2025-12-07T10:15:00",
  "error": {
    "code": "AUTH_010",
    "message": "Account not activated",
    "details": "Please activate your account via email before logging in",
    "status": 403,
    "path": "/api/auth/login",
    "method": "POST"
  }
}
```

### ❌ Error: Account Locked (403)

**Error Code**: `AUTH_011`

```json
{
  "success": false,
  "timestamp": "2025-12-07T10:15:00",
  "error": {
    "code": "AUTH_011",
    "message": "Account locked",
    "details": "Your account has been locked. Please contact support for assistance.",
    "status": 403,
    "path": "/api/auth/login",
    "method": "POST"
  }
}
```

## Error Code Summary

| Error Code | HTTP Status | Scenario | Client Action |
|-----------|-------------|----------|---------------|
| `AUTH_008` | 401 | User not found | Show "Invalid username or password" |
| `AUTH_009` | 401 | Invalid password | Show "Invalid username or password" |
| `AUTH_010` | 403 | Account not activated | Show "Please activate your account" |
| `AUTH_011` | 403 | Account locked | Show "Account locked, contact support" |

## Testing Examples

### Test 1: Successful Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

### Test 2: User Not Found

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "nonexistent",
    "password": "test123"
  }'
```

**Expected**: 401 with `AUTH_008`

### Test 3: Invalid Password

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "wrongpassword"
  }'
```

**Expected**: 401 with `AUTH_009`

### Test 4: Account Not Activated

```bash
# First create user with active=false
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "inactive_user",
    "password": "password123"
  }'
```

**Expected**: 403 with `AUTH_010`

### Test 5: Account Locked

```bash
# First create user with locked=true
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "locked_user",
    "password": "password123"
  }'
```

**Expected**: 403 with `AUTH_011`

## Client Implementation Example

### JavaScript/TypeScript

```typescript
async function login(username: string, password: string) {
  try {
    const response = await fetch('http://localhost:8080/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    
    const data = await response.json();
    
    if (data.success) {
      // Login successful
      localStorage.setItem('token', data.data.token);
      localStorage.setItem('user', JSON.stringify(data.data.user));
      return { success: true, user: data.data.user };
    } else {
      // Handle specific error codes
      switch (data.error.code) {
        case 'AUTH_008':
        case 'AUTH_009':
          return { success: false, message: 'Invalid username or password' };
        case 'AUTH_010':
          return { success: false, message: 'Please activate your account via email' };
        case 'AUTH_011':
          return { success: false, message: 'Your account has been locked. Contact support.' };
        default:
          return { success: false, message: 'Login failed' };
      }
    }
  } catch (error) {
    return { success: false, message: 'Network error' };
  }
}
```

### Java/Android

```java
public class LoginResponse {
    public boolean success;
    public String errorCode;
    public String message;
    public UserData user;
    public String token;
}

public LoginResponse login(String username, String password) {
    // Make API call
    Response response = apiService.login(username, password);
    
    if (response.success) {
        // Save token
        sharedPreferences.edit()
            .putString("token", response.data.token)
            .apply();
        return response;
    } else {
        // Handle errors based on code
        String errorCode = response.error.code;
        switch (errorCode) {
            case "AUTH_008":
            case "AUTH_009":
                return new LoginResponse(false, "Invalid credentials");
            case "AUTH_010":
                return new LoginResponse(false, "Account not activated");
            case "AUTH_011":
                return new LoginResponse(false, "Account locked");
            default:
                return new LoginResponse(false, "Login failed");
        }
    }
}
```

## Security Notes

1. **Password Security**: Passwords are hashed with BCrypt before storage
2. **Token Security**: Tokens are signed with HMAC-SHA256
3. **HTTPS**: Always use HTTPS in production
4. **Rate Limiting**: Consider adding rate limiting to prevent brute force attacks

## Configuration

### Environment Variables

```env
# JWT Configuration
JWT_SECRET=your-secret-key-minimum-256-bits
JWT_EXPIRATION=3600  # 1 hour
```

### application.yml

```yaml
app:
  jwt:
    secret: ${JWT_SECRET}
    expiration: ${JWT_EXPIRATION:3600}
```

## Related Documentation

- [ERROR_HANDLING_GUIDE.md](ERROR_HANDLING_GUIDE.md) - Complete error handling guide
- [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md) - Authentication system overview
