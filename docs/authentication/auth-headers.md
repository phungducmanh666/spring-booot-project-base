# Authentication Header Configuration Guide

## Tổng quan

Hệ thống xác thực cho phép bạn tùy chỉnh tên các header keys thông qua biến môi trường. Điều này giúp hệ thống linh hoạt và dễ dàng tích hợp với các API Gateway hoặc hệ thống khác có naming convention khác nhau.

## Cấu hình Header Names

### 1. Qua Environment Variables (Ưu tiên cao nhất)

Thêm vào file `.env`:

```env
# Authentication Header Configuration
AUTH_HEADER_USER_ID=X-User-Id
AUTH_HEADER_USERNAME=X-User-Name
AUTH_HEADER_USER_EMAIL=X-User-Email
AUTH_HEADER_PERMISSIONS=X-User-Permissions
AUTH_HEADER_ROLES=X-User-Roles
AUTH_HEADER_AUTHORIZATION=Authorization
AUTH_HEADER_BEARER_PREFIX=Bearer 

# Enable/Disable Strategies
AUTH_HEADER_HEADER_AUTH_ENABLED=true
AUTH_HEADER_TOKEN_AUTH_ENABLED=true
```

### 2. Qua application.yml

Nếu không có biến môi trường, giá trị sẽ được lấy từ `application.yml`:

```yaml
auth:
  header:
    # Header names
    user-id: X-User-Id
    username: X-User-Name
    user-email: X-User-Email
    permissions: X-User-Permissions
    roles: X-User-Roles
    authorization: Authorization
    bearer-prefix: "Bearer "
    
    # Strategy toggles
    header-auth-enabled: true
    token-auth-enabled: true
```

### 3. Default Values

Nếu không cấu hình gì, hệ thống sử dụng giá trị mặc định trong `AuthHeaderProperties.java`:

```java
userId = "X-User-Id"
username = "X-User-Name"
userEmail = "X-User-Email"
permissions = "X-User-Permissions"
roles = "X-User-Roles"
authorization = "Authorization"
bearerPrefix = "Bearer "
headerAuthEnabled = true
tokenAuthEnabled = true
```

## Thứ tự ưu tiên

```
Environment Variables (.env) 
    ↓ (highest priority)
application.yml 
    ↓
Default values in AuthHeaderProperties
    ↓ (lowest priority)
```

## Use Cases

### Use Case 1: Custom Header Names cho API Gateway

Nếu API Gateway của bạn sử dụng naming convention khác:

**.env:**
```env
AUTH_HEADER_USER_ID=X-Gateway-User-ID
AUTH_HEADER_USERNAME=X-Gateway-Username
AUTH_HEADER_PERMISSIONS=X-Gateway-Permissions
AUTH_HEADER_ROLES=X-Gateway-Roles
```

**Request:**
```bash
curl http://localhost:8080/api/demo/authenticated \
  -H "X-Gateway-User-ID: 1" \
  -H "X-Gateway-Username: john" \
  -H "X-Gateway-Permissions: READ,WRITE" \
  -H "X-Gateway-Roles: USER"
```

### Use Case 2: Custom Authorization Header

Nếu bạn muốn sử dụng header khác thay vì `Authorization`:

**.env:**
```env
AUTH_HEADER_AUTHORIZATION=X-API-Token
AUTH_HEADER_BEARER_PREFIX=Token 
```

**Request:**
```bash
curl http://localhost:8080/api/demo/authenticated \
  -H "X-API-Token: Token abc123xyz"
```

### Use Case 3: Disable một Strategy

Nếu bạn chỉ muốn sử dụng Token authentication:

**.env:**
```env
AUTH_HEADER_HEADER_AUTH_ENABLED=false
AUTH_HEADER_TOKEN_AUTH_ENABLED=true
```

Hoặc chỉ Header authentication:

**.env:**
```env
AUTH_HEADER_HEADER_AUTH_ENABLED=true
AUTH_HEADER_TOKEN_AUTH_ENABLED=false
```

### Use Case 4: Multi-environment Setup

**Development (.env.dev):**
```env
AUTH_HEADER_USER_ID=X-Dev-User-Id
AUTH_HEADER_USERNAME=X-Dev-Username
```

**Production (.env.prod):**
```env
AUTH_HEADER_USER_ID=X-Prod-User-Id
AUTH_HEADER_USERNAME=X-Prod-Username
```

**Staging (.env.staging):**
```env
AUTH_HEADER_USER_ID=X-Staging-User-Id
AUTH_HEADER_USERNAME=X-Staging-Username
```

## Configuration Properties Class

Tất cả cấu hình được quản lý bởi `AuthHeaderProperties.java`:

```java
@Configuration
@ConfigurationProperties(prefix = "auth.header")
public class AuthHeaderProperties {
    private String userId = "X-User-Id";
    private String username = "X-User-Name";
    private String userEmail = "X-User-Email";
    private String permissions = "X-User-Permissions";
    private String roles = "X-User-Roles";
    private String authorization = "Authorization";
    private String bearerPrefix = "Bearer ";
    private boolean headerAuthEnabled = true;
    private boolean tokenAuthEnabled = true;
    
    // Getters and Setters
}
```

## Sử dụng trong Code

### Access Configuration Values

```java
@Autowired
private AuthHeaderProperties headerProperties;

public void example() {
    String userIdHeader = headerProperties.getUserId();
    String usernameHeader = headerProperties.getUsername();
    boolean isHeaderAuthEnabled = headerProperties.isHeaderAuthEnabled();
}
```

### Strategy Implementation

Strategies tự động sử dụng configured header names:

```java
@Component
@RequiredArgsConstructor
public class HeaderPermissionAuthenticationStrategy implements AuthenticationStrategy {
    
    private final AuthHeaderProperties headerProperties;
    
    @Override
    public boolean canAuthenticate(HttpServletRequest request) {
        // Uses configured header name
        String userId = request.getHeader(headerProperties.getUserId());
        return userId != null && !userId.trim().isEmpty();
    }
}
```

## Testing với Custom Headers

### Test Script với Custom Headers

```powershell
# Set custom headers in environment
$env:AUTH_HEADER_USER_ID = "X-Custom-User-Id"
$env:AUTH_HEADER_USERNAME = "X-Custom-Username"

# Restart application
mvn spring-boot:run

# Test with custom headers
curl http://localhost:8080/api/demo/authenticated `
  -H "X-Custom-User-Id: 1" `
  -H "X-Custom-Username: john"
```

### Test với cURL

```bash
# Export environment variables
export AUTH_HEADER_USER_ID=X-Custom-User-Id
export AUTH_HEADER_USERNAME=X-Custom-Username

# Restart application
mvn spring-boot:run

# Test
curl http://localhost:8080/api/demo/authenticated \
  -H "X-Custom-User-Id: 1" \
  -H "X-Custom-Username: john"
```

## Validation

### Check Current Configuration

Tạo endpoint để xem cấu hình hiện tại:

```java
@RestController
@RequestMapping("/api/config")
public class ConfigController {
    
    @Autowired
    private AuthHeaderProperties headerProperties;
    
    @GetMapping("/auth-headers")
    public ResponseEntity<?> getAuthHeaderConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("userId", headerProperties.getUserId());
        config.put("username", headerProperties.getUsername());
        config.put("userEmail", headerProperties.getUserEmail());
        config.put("permissions", headerProperties.getPermissions());
        config.put("roles", headerProperties.getRoles());
        config.put("authorization", headerProperties.getAuthorization());
        config.put("bearerPrefix", headerProperties.getBearerPrefix());
        config.put("headerAuthEnabled", headerProperties.isHeaderAuthEnabled());
        config.put("tokenAuthEnabled", headerProperties.isTokenAuthEnabled());
        return ResponseEntity.ok(config);
    }
}
```

### Verify Configuration

```bash
curl http://localhost:8080/api/config/auth-headers
```

**Response:**
```json
{
  "userId": "X-User-Id",
  "username": "X-User-Name",
  "userEmail": "X-User-Email",
  "permissions": "X-User-Permissions",
  "roles": "X-User-Roles",
  "authorization": "Authorization",
  "bearerPrefix": "Bearer ",
  "headerAuthEnabled": true,
  "tokenAuthEnabled": true
}
```

## Best Practices

### 1. Use Environment Variables for Production

```env
# .env (not committed to git)
AUTH_HEADER_USER_ID=X-Production-User-Id
AUTH_HEADER_USERNAME=X-Production-Username
```

### 2. Document Custom Headers

Nếu sử dụng custom headers, document trong README:

```markdown
## Authentication Headers

This service uses the following custom headers:
- `X-Gateway-User-ID` - User ID
- `X-Gateway-Username` - Username
- `X-Gateway-Permissions` - Comma-separated permissions
```

### 3. Consistent Naming Convention

Giữ naming convention nhất quán trong toàn bộ hệ thống:

```env
# Good - consistent prefix
AUTH_HEADER_USER_ID=X-Gateway-User-Id
AUTH_HEADER_USERNAME=X-Gateway-Username
AUTH_HEADER_USER_EMAIL=X-Gateway-Email

# Bad - inconsistent
AUTH_HEADER_USER_ID=X-Gateway-User-Id
AUTH_HEADER_USERNAME=Username
AUTH_HEADER_USER_EMAIL=Email-Header
```

### 4. Use Descriptive Names

```env
# Good - descriptive
AUTH_HEADER_USER_ID=X-API-Gateway-User-Identifier
AUTH_HEADER_USERNAME=X-API-Gateway-Username

# Bad - too generic
AUTH_HEADER_USER_ID=X-ID
AUTH_HEADER_USERNAME=X-Name
```

## Troubleshooting

### Issue: Headers không được nhận diện

**Kiểm tra:**
1. Verify header name trong request match với configured name
2. Check logs để xem configured header names
3. Restart application sau khi thay đổi .env

```bash
# Check logs
tail -f logs/application.log | grep "Reading authentication from headers"
```

### Issue: Environment variables không được load

**Solution:**
1. Verify .env file tồn tại ở project root
2. Restart application
3. Check DotenvConfig.java đã load .env chưa

```bash
# Verify .env is loaded
mvn spring-boot:run | grep "AUTH_HEADER"
```

### Issue: Strategy bị disable

**Check:**
```env
# Make sure these are set to true
AUTH_HEADER_HEADER_AUTH_ENABLED=true
AUTH_HEADER_TOKEN_AUTH_ENABLED=true
```

## Migration Guide

### Migrating from Hardcoded Headers

**Before:**
```java
String userId = request.getHeader("X-User-Id");
```

**After:**
```java
String userId = request.getHeader(headerProperties.getUserId());
```

### Migrating Existing Clients

1. **Phase 1**: Support both old and new headers
2. **Phase 2**: Notify clients to migrate
3. **Phase 3**: Remove old header support

## Examples

### Example 1: Kong API Gateway Integration

```env
AUTH_HEADER_USER_ID=X-Kong-User-Id
AUTH_HEADER_USERNAME=X-Kong-Username
AUTH_HEADER_PERMISSIONS=X-Kong-Permissions
AUTH_HEADER_ROLES=X-Kong-Roles
```

### Example 2: AWS API Gateway Integration

```env
AUTH_HEADER_USER_ID=X-Amzn-User-Id
AUTH_HEADER_USERNAME=X-Amzn-Username
AUTH_HEADER_AUTHORIZATION=X-Amzn-Authorization
```

### Example 3: Custom Internal Gateway

```env
AUTH_HEADER_USER_ID=X-Internal-Gateway-User-ID
AUTH_HEADER_USERNAME=X-Internal-Gateway-Username
AUTH_HEADER_USER_EMAIL=X-Internal-Gateway-Email
AUTH_HEADER_PERMISSIONS=X-Internal-Gateway-Permissions
AUTH_HEADER_ROLES=X-Internal-Gateway-Roles
```

## Summary

✅ **Flexible Configuration**: Customize header names via environment variables  
✅ **Multiple Sources**: Support .env, application.yml, and default values  
✅ **Priority System**: Environment variables have highest priority  
✅ **Easy Integration**: Works with any API Gateway or naming convention  
✅ **Runtime Toggle**: Enable/disable strategies without code changes  
✅ **Production Ready**: Secure configuration management  

## Related Documentation

- [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md) - Main authentication guide
- [AUTHENTICATION_QUICKSTART.md](AUTHENTICATION_QUICKSTART.md) - Quick start guide
- [ENV_GUIDE.md](ENV_GUIDE.md) - Environment variables guide
