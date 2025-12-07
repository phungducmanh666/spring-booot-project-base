# JWT Implementation Guide

## Tổng quan

Hệ thống đã được nâng cấp để sử dụng JWT (JSON Web Token) thực sự với thư viện jjwt.

## JWT Library

### Dependencies

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

## JWT Token Structure

### Claims

JWT token chứa các claims sau:

```json
{
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "active": true,
  "locked": false,
  "sub": "john_doe",
  "iat": 1733542500,
  "exp": 1733546100
}
```

### Token Format

```
eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjEsInVzZXJuYW1lIjoiam9obl9kb2UiLCJlbWFpbCI6ImpvaG5AZXhhbXBsZS5jb20iLCJmdWxsTmFtZSI6IkpvaG4gRG9lIiwiYWN0aXZlIjp0cnVlLCJsb2NrZWQiOmZhbHNlLCJzdWIiOiJqb2huX2RvZSIsImlhdCI6MTczMzU0MjUwMCwiZXhwIjoxNzMzNTQ2MTAwfQ.signature
```

**Parts:**
1. Header (algorithm and type)
2. Payload (claims)
3. Signature (HMAC-SHA256)

## JwtUtil Methods

### Generate Token

```java
public String generateToken(User user)
```

Tạo JWT token với claims từ user object.

**Example:**
```java
String token = jwtUtil.generateToken(user);
// Returns: eyJhbGciOiJIUzI1NiJ9...
```

### Extract Claims

```java
public Claims extractAllClaims(String token)
public String extractUsername(String token)
public Long extractUserId(String token)
public String extractEmail(String token)
public Date extractExpiration(String token)
```

**Example:**
```java
String username = jwtUtil.extractUsername(token);
Long userId = jwtUtil.extractUserId(token);
Date expiration = jwtUtil.extractExpiration(token);
```

### Validate Token

```java
public boolean validateToken(String token)
public boolean validateToken(String token, String username)
```

**Example:**
```java
if (jwtUtil.validateToken(token)) {
    // Token is valid and not expired
}

if (jwtUtil.validateToken(token, "john_doe")) {
    // Token is valid, not expired, and belongs to john_doe
}
```

### Check Expiration

```java
public boolean isTokenExpired(String token)
```

**Example:**
```java
if (jwtUtil.isTokenExpired(token)) {
    // Token has expired
}
```

## Configuration

### Environment Variables

```env
JWT_SECRET=your-secret-key-minimum-256-bits-for-hmac-sha256
JWT_EXPIRATION=3600  # 1 hour in seconds
```

### application.yml

```yaml
app:
  jwt:
    secret: ${JWT_SECRET:my-secret-key-change-this-in-production-minimum-256-bits}
    expiration: ${JWT_EXPIRATION:3600}
```

## Security Best Practices

### 1. Secret Key

> [!IMPORTANT]
> **Secret Key Requirements**
> - Minimum 256 bits (32 characters) for HMAC-SHA256
> - Use cryptographically secure random string
> - Store in environment variable, never in code
> - Rotate periodically

**Generate secure secret:**
```bash
# Linux/Mac
openssl rand -base64 32

# PowerShell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
```

### 2. Token Expiration

> [!WARNING]
> **Expiration Time**
> - Short-lived tokens (1 hour recommended)
> - Use refresh tokens for longer sessions
> - Balance security vs user experience

### 3. HTTPS Only

> [!CAUTION]
> **Always use HTTPS in production**
> - JWT tokens are bearer tokens
> - Anyone with token can impersonate user
> - HTTPS prevents token interception

## Usage in Authentication

### Login Flow

```java
@Override
public LoginResponse login(LoginRequest request) {
    // 1. Validate user credentials
    User user = findAndValidateUser(request);
    
    // 2. Generate JWT token
    String token = jwtUtil.generateToken(user);
    
    // 3. Return response with token
    return LoginResponse.builder()
        .token(token)
        .tokenType("Bearer")
        .expiresIn(jwtUtil.getExpirationTime())
        .user(userInfo)
        .build();
}
```

### Token Validation in Filter

```java
String authHeader = request.getHeader("Authorization");
if (authHeader != null && authHeader.startsWith("Bearer ")) {
    String token = authHeader.substring(7);
    
    if (jwtUtil.validateToken(token)) {
        String username = jwtUtil.extractUsername(token);
        Long userId = jwtUtil.extractUserId(token);
        
        // Create authentication object
        // Set in SecurityContext
    }
}
```

## Client Usage

### Store Token

```javascript
// After successful login
const response = await fetch('/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username, password })
});

const data = await response.json();
if (data.success) {
  // Store token
  localStorage.setItem('token', data.data.token);
  localStorage.setItem('tokenExpiry', Date.now() + data.data.expiresIn * 1000);
}
```

### Send Token in Requests

```javascript
// Include token in Authorization header
const token = localStorage.getItem('token');

const response = await fetch('/api/protected-endpoint', {
  headers: {
    'Authorization': `Bearer ${token}`
  }
});
```

### Check Token Expiration

```javascript
function isTokenExpired() {
  const expiry = localStorage.getItem('tokenExpiry');
  return Date.now() > parseInt(expiry);
}

if (isTokenExpired()) {
  // Redirect to login or refresh token
}
```

## Decoding JWT (Client-side)

```javascript
function parseJwt(token) {
  const base64Url = token.split('.')[1];
  const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
  const jsonPayload = decodeURIComponent(
    atob(base64).split('').map(c => 
      '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
    ).join('')
  );
  return JSON.parse(jsonPayload);
}

const token = localStorage.getItem('token');
const claims = parseJwt(token);
console.log('User ID:', claims.userId);
console.log('Username:', claims.username);
console.log('Expires:', new Date(claims.exp * 1000));
```

## Testing JWT

### Test Token Generation

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john_doe","password":"password123"}'
```

**Response:**
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 3600
  }
}
```

### Decode Token Online

Visit https://jwt.io and paste your token to decode and verify.

### Test Protected Endpoint

```bash
TOKEN="eyJhbGciOiJIUzI1NiJ9..."

curl http://localhost:8080/api/demo/authenticated \
  -H "Authorization: Bearer $TOKEN"
```

## Troubleshooting

### Issue: "Invalid JWT signature"

**Cause**: Secret key mismatch or token tampered with.

**Solution**: Verify JWT_SECRET is same as when token was generated.

### Issue: "JWT expired"

**Cause**: Token expiration time passed.

**Solution**: Login again to get new token or implement refresh token.

### Issue: "Malformed JWT"

**Cause**: Token format is invalid.

**Solution**: Check token is complete (3 parts separated by dots).

## Migration from Old TokenUtil

Old `TokenUtil` used custom format. New `JwtUtil` uses standard JWT:

**Old Format:**
```
base64(userId:username:email:timestamp:signature)
```

**New Format (JWT):**
```
header.payload.signature
```

**Benefits:**
- ✅ Industry standard
- ✅ Better security
- ✅ More features (claims, expiration)
- ✅ Library support
- ✅ Easier to debug (jwt.io)

## Related Documentation

- [LOGIN_FLOW_GUIDE.md](LOGIN_FLOW_GUIDE.md) - Login flow documentation
- [ERROR_HANDLING_GUIDE.md](ERROR_HANDLING_GUIDE.md) - Error handling
- [JWT.io](https://jwt.io) - JWT debugger
- [jjwt Documentation](https://github.com/jwtk/jjwt) - Library docs
