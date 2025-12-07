# Authentication System - Quick Start

## Tổng quan

Hệ thống xác thực đa chiến lược cho phép xác thực người dùng qua:
1. **HTTP Headers** - Lấy permissions trực tiếp từ headers
2. **Bearer Token** - Xác thực qua JWT hoặc custom token

## Cấu trúc Files

```
src/main/java/com/datn/servicesv2/
├── security/
│   ├── AuthenticationStrategy.java          # Interface chính
│   ├── AuthenticationException.java         # Custom exception
│   ├── UserAuthenticationDetails.java       # DTO chứa user info
│   ├── filter/
│   │   └── MultiStrategyAuthenticationFilter.java  # Filter xử lý auth
│   └── strategy/
│       ├── HeaderPermissionAuthenticationStrategy.java  # Header auth
│       └── TokenAuthenticationStrategy.java            # Token auth
├── config/
│   └── SecurityConfig.java                  # Spring Security config
└── controller/
    └── DemoController.java                  # Demo endpoints
```

## Quick Test

### 1. Chạy ứng dụng

```bash
mvn spring-boot:run
```

### 2. Test với cURL

#### Public endpoint (không cần auth)
```bash
curl http://localhost:8080/api/demo/public
```

#### Header-based authentication
```bash
curl http://localhost:8080/api/demo/authenticated \
  -H "X-User-Id: 1" \
  -H "X-User-Name: john" \
  -H "X-User-Email: john@example.com" \
  -H "X-User-Permissions: READ,WRITE" \
  -H "X-User-Roles: USER,ADMIN"
```

#### Token-based authentication
```bash
# Tạo token (format: userId:username:email:permissions:roles)
TOKEN=$(echo -n "1:jane:jane@example.com:READ,WRITE:USER" | base64)

# Sử dụng token
curl http://localhost:8080/api/demo/authenticated \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Test với PowerShell Script

```powershell
.\test-authentication.ps1
```

Script này sẽ test tất cả các scenarios:
- ✅ Public endpoint
- ✅ Header authentication
- ✅ Token authentication
- ✅ Role-based access (ADMIN)
- ✅ Permission-based access (READ, WRITE)
- ❌ Unauthorized access (401)
- ❌ Forbidden access (403)

## Demo Endpoints

| Endpoint | Auth Required | Permission/Role | Description |
|----------|---------------|-----------------|-------------|
| `GET /api/demo/public` | ❌ No | - | Public endpoint |
| `GET /api/demo/authenticated` | ✅ Yes | Any | Authenticated users |
| `GET /api/demo/me` | ✅ Yes | Any | Get current user info |
| `GET /api/demo/admin` | ✅ Yes | ROLE_ADMIN | Admin only |
| `GET /api/demo/read` | ✅ Yes | PERMISSION_READ | Read permission |
| `GET /api/demo/write` | ✅ Yes | PERMISSION_WRITE | Write permission |

## Sử dụng trong Code

### Lấy thông tin user

```java
@GetMapping("/example")
public ResponseEntity<?> example(Authentication authentication) {
    UserAuthenticationDetails user = 
        (UserAuthenticationDetails) authentication.getPrincipal();
    
    Long userId = user.getUserId();
    String username = user.getUsername();
    Set<String> permissions = user.getPermissions();
    
    return ResponseEntity.ok(user);
}
```

### Kiểm tra quyền với @PreAuthorize

```java
// Kiểm tra role
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin")
public ResponseEntity<?> adminOnly() { ... }

// Kiểm tra permission
@PreAuthorize("hasAuthority('PERMISSION_WRITE')")
@PostMapping("/create")
public ResponseEntity<?> create() { ... }

// Nhiều điều kiện
@PreAuthorize("hasRole('ADMIN') or hasAuthority('PERMISSION_DELETE')")
@DeleteMapping("/delete/{id}")
public ResponseEntity<?> delete(@PathVariable Long id) { ... }
```

## Thêm Strategy mới

```java
@Component
public class ApiKeyAuthenticationStrategy implements AuthenticationStrategy {
    
    @Override
    public boolean canAuthenticate(HttpServletRequest request) {
        return request.getHeader("X-API-Key") != null;
    }
    
    @Override
    public Authentication authenticate(HttpServletRequest request) {
        String apiKey = request.getHeader("X-API-Key");
        // Validate API key và tạo Authentication
        // ...
    }
    
    @Override
    public int getPriority() {
        return 25; // Higher priority
    }
    
    @Override
    public String getStrategyName() {
        return "ApiKeyAuthentication";
    }
}
```

## Tài liệu chi tiết

- 📖 [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md) - Hướng dẫn chi tiết
- 🧪 [test-authentication.ps1](test-authentication.ps1) - Test script
- 🔧 [ENV_TESTING_GUIDE.md](ENV_TESTING_GUIDE.md) - Environment variables testing

## Architecture Flow

```
Request
  ↓
MultiStrategyAuthenticationFilter
  ↓
Sort strategies by priority
  ↓
Try each strategy:
  - HeaderPermissionAuthenticationStrategy (priority: 50)
  - TokenAuthenticationStrategy (priority: 100)
  ↓
First matching strategy authenticates
  ↓
Set Authentication in SecurityContext
  ↓
Continue to Controller
  ↓
@PreAuthorize checks permissions/roles
  ↓
Response
```

## Priority System

Strategies với priority thấp hơn được thử trước:

- **50**: Header-based authentication (ưu tiên cao)
- **100**: Token-based authentication
- **Custom**: Bạn có thể set bất kỳ giá trị nào

## Security Notes

⚠️ **Important for Production:**

1. **Use HTTPS**: Luôn dùng HTTPS để bảo vệ headers và tokens
2. **Validate JWT**: Implement proper JWT validation với signature
3. **Token Expiration**: Thêm kiểm tra expiration time
4. **Rate Limiting**: Thêm rate limiting để chống brute force
5. **Audit Logging**: Log tất cả authentication attempts

## Next Steps

- [ ] Implement proper JWT validation (use jjwt library)
- [ ] Add token expiration checking
- [ ] Add refresh token support
- [ ] Implement OAuth2 strategy
- [ ] Add API key strategy
- [ ] Add rate limiting
- [ ] Add authentication caching
- [ ] Add metrics and monitoring

## Support

Nếu gặp vấn đề, check:
1. Application logs
2. Strategy được sử dụng (log level: DEBUG)
3. Headers/token format
4. SecurityConfig public endpoints
5. @PreAuthorize expressions

## License

MIT License
