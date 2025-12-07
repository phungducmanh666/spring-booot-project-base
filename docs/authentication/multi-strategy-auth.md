# Multi-Strategy Authentication System

## Tổng quan

Hệ thống xác thực đa chiến lược (Multi-Strategy Authentication) cho phép ứng dụng hỗ trợ nhiều phương thức xác thực khác nhau thông qua một interface chung. Hiện tại hỗ trợ:

1. **Header-based Authentication**: Lấy permissions trực tiếp từ HTTP headers
2. **Token-based Authentication**: Xác thực qua JWT hoặc custom token

## Kiến trúc

### 1. Interface chính: `AuthenticationStrategy`

Interface định nghĩa các phương thức cần thiết cho một chiến lược xác thực:

```java
public interface AuthenticationStrategy {
    boolean canAuthenticate(HttpServletRequest request);
    Authentication authenticate(HttpServletRequest request);
    int getPriority();
    String getStrategyName();
}
```

### 2. Implementations

#### A. HeaderPermissionAuthenticationStrategy

Đọc thông tin xác thực từ HTTP headers.

**Headers yêu cầu:**
- `X-User-Id`: ID của user
- `X-User-Name`: Username
- `X-User-Email`: Email của user
- `X-User-Permissions`: Danh sách permissions (phân cách bằng dấu phẩy)
- `X-User-Roles`: Danh sách roles (phân cách bằng dấu phẩy)

**Ưu điểm:**
- Đơn giản, nhanh chóng
- Phù hợp cho kiến trúc microservices với API Gateway
- Gateway đã xác thực và truyền thông tin qua headers

**Priority:** 50 (ưu tiên cao)

#### B. TokenAuthenticationStrategy

Xác thực qua token trong Authorization header.

**Header format:**
```
Authorization: Bearer <token>
```

**Hỗ trợ:**
- JWT tokens (3 parts separated by dots)
- Simple custom tokens (base64 encoded)

**Ưu điểm:**
- Bảo mật cao hơn
- Phù hợp cho client-side applications
- Có thể verify signature và expiration

**Priority:** 100 (ưu tiên thấp hơn header-based)

### 3. Filter: `MultiStrategyAuthenticationFilter`

Filter này:
- Sắp xếp các strategies theo priority
- Thử từng strategy theo thứ tự
- Sử dụng strategy đầu tiên có thể xử lý request
- Set authentication vào SecurityContext

## Cách sử dụng

### 1. Header-based Authentication

**Ví dụ với cURL:**

```bash
curl -X GET http://localhost:8080/api/demo/authenticated \
  -H "X-User-Id: 1" \
  -H "X-User-Name: john_doe" \
  -H "X-User-Email: john@example.com" \
  -H "X-User-Permissions: READ,WRITE,DELETE" \
  -H "X-User-Roles: USER,ADMIN"
```

**Ví dụ với JavaScript (Fetch API):**

```javascript
fetch('http://localhost:8080/api/demo/authenticated', {
  method: 'GET',
  headers: {
    'X-User-Id': '1',
    'X-User-Name': 'john_doe',
    'X-User-Email': 'john@example.com',
    'X-User-Permissions': 'READ,WRITE,DELETE',
    'X-User-Roles': 'USER,ADMIN'
  }
})
.then(response => response.json())
.then(data => console.log(data));
```

**Response:**

```json
{
  "message": "Successfully authenticated",
  "authenticated": true,
  "userId": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "permissions": ["READ", "WRITE", "DELETE"],
  "roles": ["USER", "ADMIN"],
  "authorities": [
    "PERMISSION_READ",
    "PERMISSION_WRITE",
    "PERMISSION_DELETE",
    "ROLE_USER",
    "ROLE_ADMIN"
  ]
}
```

### 2. Token-based Authentication

#### A. Sử dụng Simple Token

**Tạo token:**

```bash
# Format: userId:username:email:permissions:roles
# Example: 1:jane_doe:jane@example.com:READ,WRITE:USER
echo -n "1:jane_doe:jane@example.com:READ,WRITE:USER" | base64
# Output: MTpqYW5lX2RvZTpqYW5lQGV4YW1wbGUuY29tOlJFQUQsV1JJVEU6VVNFUg==
```

**Sử dụng token:**

```bash
curl -X GET http://localhost:8080/api/demo/authenticated \
  -H "Authorization: Bearer MTpqYW5lX2RvZTpqYW5lQGV4YW1wbGUuY29tOlJFQUQsV1JJVEU6VVNFUg=="
```

**Ví dụ với JavaScript:**

```javascript
// Create token
const tokenData = "1:jane_doe:jane@example.com:READ,WRITE:USER";
const token = btoa(tokenData);

// Use token
fetch('http://localhost:8080/api/demo/authenticated', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`
  }
})
.then(response => response.json())
.then(data => console.log(data));
```

#### B. Sử dụng JWT Token

**TODO:** Implement proper JWT validation

Hiện tại JWT được parse nhưng chưa validate signature. Để sử dụng JWT đầy đủ:

1. Thêm dependency vào `pom.xml`:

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

2. Update `TokenAuthenticationStrategy.parseJwtToken()` method

## Demo Endpoints

### Public Endpoints (không cần authentication)

```bash
# Public endpoint
curl http://localhost:8080/api/demo/public
```

### Protected Endpoints (cần authentication)

```bash
# Authenticated endpoint (chỉ cần đăng nhập)
curl http://localhost:8080/api/demo/authenticated \
  -H "X-User-Id: 1" \
  -H "X-User-Name: john"

# Get current user info
curl http://localhost:8080/api/demo/me \
  -H "X-User-Id: 1" \
  -H "X-User-Name: john"
```

### Role-based Endpoints

```bash
# Admin endpoint (cần ADMIN role)
curl http://localhost:8080/api/demo/admin \
  -H "X-User-Id: 1" \
  -H "X-User-Name: admin" \
  -H "X-User-Roles: ADMIN"
```

### Permission-based Endpoints

```bash
# READ permission endpoint
curl http://localhost:8080/api/demo/read \
  -H "X-User-Id: 1" \
  -H "X-User-Name: john" \
  -H "X-User-Permissions: READ"

# WRITE permission endpoint
curl http://localhost:8080/api/demo/write \
  -H "X-User-Id: 1" \
  -H "X-User-Name: john" \
  -H "X-User-Permissions: WRITE"
```

## Sử dụng trong Controller

### 1. Lấy thông tin user đã authenticate

```java
@GetMapping("/example")
public ResponseEntity<?> example(Authentication authentication) {
    if (authentication.getPrincipal() instanceof UserAuthenticationDetails userDetails) {
        Long userId = userDetails.getUserId();
        String username = userDetails.getUsername();
        Set<String> permissions = userDetails.getPermissions();
        // ...
    }
    return ResponseEntity.ok("Success");
}
```

### 2. Sử dụng @PreAuthorize

```java
// Kiểm tra role
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin-only")
public ResponseEntity<?> adminOnly() {
    return ResponseEntity.ok("Admin access");
}

// Kiểm tra permission
@PreAuthorize("hasAuthority('PERMISSION_WRITE')")
@PostMapping("/create")
public ResponseEntity<?> create() {
    return ResponseEntity.ok("Created");
}

// Kiểm tra nhiều điều kiện
@PreAuthorize("hasRole('ADMIN') or hasAuthority('PERMISSION_DELETE')")
@DeleteMapping("/delete/{id}")
public ResponseEntity<?> delete(@PathVariable Long id) {
    return ResponseEntity.ok("Deleted");
}
```

### 3. Kiểm tra programmatically

```java
@GetMapping("/check")
public ResponseEntity<?> check(Authentication authentication) {
    boolean hasReadPermission = authentication.getAuthorities().stream()
        .anyMatch(a -> a.getAuthority().equals("PERMISSION_READ"));
    
    if (hasReadPermission) {
        // Do something
    }
    
    return ResponseEntity.ok("Checked");
}
```

## Thêm Strategy mới

Để thêm một authentication strategy mới:

### 1. Tạo class implement `AuthenticationStrategy`

```java
@Slf4j
@Component
public class CustomAuthenticationStrategy implements AuthenticationStrategy {

    @Override
    public boolean canAuthenticate(HttpServletRequest request) {
        // Kiểm tra xem strategy này có thể xử lý request không
        return request.getHeader("X-Custom-Auth") != null;
    }

    @Override
    public Authentication authenticate(HttpServletRequest request) {
        // Xử lý authentication
        String customAuth = request.getHeader("X-Custom-Auth");
        
        // Validate và parse
        // ...
        
        // Tạo UserAuthenticationDetails
        UserAuthenticationDetails userDetails = UserAuthenticationDetails.builder()
            .userId(1L)
            .username("custom_user")
            .build();
        
        // Tạo authorities
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        
        // Return authentication
        return new UsernamePasswordAuthenticationToken(
            userDetails, null, authorities
        );
    }

    @Override
    public int getPriority() {
        return 75; // Priority giữa header (50) và token (100)
    }

    @Override
    public String getStrategyName() {
        return "CustomAuthentication";
    }
}
```

### 2. Spring tự động đăng ký

Vì class được annotate với `@Component`, Spring sẽ tự động:
- Tạo bean
- Inject vào `MultiStrategyAuthenticationFilter`
- Sử dụng trong authentication flow

## Error Handling

### 401 Unauthorized

Khi authentication thất bại:

```json
{
  "error": "Authentication failed",
  "message": "Missing required authentication headers",
  "strategy": "HeaderPermissionAuthentication"
}
```

### 403 Forbidden

Khi user không có quyền truy cập:

```json
{
  "timestamp": "2025-12-07T09:00:00.000+00:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied",
  "path": "/api/demo/admin"
}
```

## Testing

### Unit Tests

```java
@Test
void testHeaderAuthentication() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader("X-User-Id", "1");
    request.addHeader("X-User-Name", "test");
    
    HeaderPermissionAuthenticationStrategy strategy = 
        new HeaderPermissionAuthenticationStrategy();
    
    assertTrue(strategy.canAuthenticate(request));
    
    Authentication auth = strategy.authenticate(request);
    assertNotNull(auth);
    assertTrue(auth.isAuthenticated());
}
```

### Integration Tests

```java
@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testHeaderBasedAuth() throws Exception {
        mockMvc.perform(get("/api/demo/authenticated")
                .header("X-User-Id", "1")
                .header("X-User-Name", "test"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.authenticated").value(true));
    }
}
```

## Best Practices

1. **Sử dụng HTTPS**: Luôn sử dụng HTTPS trong production để bảo vệ headers và tokens
2. **Validate Input**: Luôn validate và sanitize input từ headers/tokens
3. **Token Expiration**: Implement token expiration cho token-based auth
4. **Rate Limiting**: Thêm rate limiting để chống brute force
5. **Logging**: Log authentication attempts (success và failure)
6. **Monitoring**: Monitor authentication failures và suspicious activities

## Roadmap

- [ ] Implement proper JWT validation with signature verification
- [ ] Add token expiration checking
- [ ] Add refresh token support
- [ ] Implement OAuth2 authentication strategy
- [ ] Add API key authentication strategy
- [ ] Add rate limiting
- [ ] Add authentication caching
- [ ] Add metrics and monitoring

## Troubleshooting

### Authentication không hoạt động

1. Kiểm tra logs để xem strategy nào được sử dụng
2. Verify headers/token format đúng
3. Kiểm tra SecurityConfig có đăng ký filter chưa
4. Verify endpoint không nằm trong danh sách public endpoints

### 403 Forbidden mặc dù đã authenticate

1. Kiểm tra authorities được set đúng chưa
2. Verify @PreAuthorize expression
3. Kiểm tra role/permission naming (ROLE_ prefix, PERMISSION_ prefix)

### Performance issues

1. Consider caching authentication results
2. Optimize token parsing
3. Use async authentication for external validation
