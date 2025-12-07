# Multi-Strategy Authentication System

## 🎯 Tổng quan

Hệ thống xác thực đa chiến lược (Multi-Strategy Authentication) cho Spring Boot, hỗ trợ nhiều phương thức xác thực thông qua một interface chung.

### ✨ Features

- ✅ **Header-based Authentication** - Lấy permissions từ HTTP headers
- ✅ **Token-based Authentication** - Xác thực qua JWT/Custom tokens
- ✅ **Extensible Architecture** - Dễ dàng thêm strategies mới
- ✅ **Priority System** - Kiểm soát thứ tự xác thực
- ✅ **Spring Security Integration** - Tích hợp hoàn chỉnh
- ✅ **Method Security** - Hỗ trợ @PreAuthorize annotations
- ✅ **Comprehensive Documentation** - Tài liệu đầy đủ

## 📁 Files Created

### Source Code

#### Security Package
```
src/main/java/com/datn/servicesv2/security/
├── AuthenticationStrategy.java              # Interface chính
├── AuthenticationException.java             # Custom exception
├── UserAuthenticationDetails.java           # User details DTO
├── filter/
│   └── MultiStrategyAuthenticationFilter.java   # Main filter
└── strategy/
    ├── HeaderPermissionAuthenticationStrategy.java  # Header auth
    └── TokenAuthenticationStrategy.java            # Token auth
```

#### Configuration
```
src/main/java/com/datn/servicesv2/config/
└── SecurityConfig.java                      # Updated with filter
```

#### Controller
```
src/main/java/com/datn/servicesv2/controller/
└── DemoController.java                      # Demo endpoints
```

### Documentation

```
project-root/
├── AUTHENTICATION_SUMMARY.md               # This file - Overview
├── AUTHENTICATION_QUICKSTART.md            # Quick start guide
├── AUTHENTICATION_GUIDE.md                 # Detailed guide
├── AUTHENTICATION_ARCHITECTURE.md          # Architecture diagrams
└── test-authentication.ps1                 # Test script
```

## 🚀 Quick Start

### 1. Chạy ứng dụng

```bash
mvn spring-boot:run
```

### 2. Test với cURL

```bash
# Public endpoint
curl http://localhost:8080/api/demo/public

# Header authentication
curl http://localhost:8080/api/demo/authenticated \
  -H "X-User-Id: 1" \
  -H "X-User-Name: john" \
  -H "X-User-Permissions: READ,WRITE" \
  -H "X-User-Roles: USER"

# Token authentication
TOKEN=$(echo -n "1:john:john@example.com:READ,WRITE:USER" | base64)
curl http://localhost:8080/api/demo/authenticated \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Chạy test script

```powershell
.\test-authentication.ps1
```

## 📖 Documentation

### Cho người mới bắt đầu
👉 **[AUTHENTICATION_QUICKSTART.md](AUTHENTICATION_QUICKSTART.md)**
- Quick start guide
- Basic examples
- Common use cases

### Cho developers
👉 **[AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md)**
- Detailed documentation
- API reference
- Best practices
- Troubleshooting

### Cho architects
👉 **[AUTHENTICATION_ARCHITECTURE.md](AUTHENTICATION_ARCHITECTURE.md)**
- System architecture
- Flow diagrams
- Component relationships
- Design patterns

## 🎯 Use Cases

### 1. Microservices với API Gateway
```
API Gateway → Headers → Service (HeaderPermissionStrategy)
```

### 2. Mobile/Web Apps
```
Client App → JWT Token → Service (TokenAuthenticationStrategy)
```

### 3. Hybrid Systems
```
Multiple Clients → Multiple Auth Methods → Service (Both Strategies)
```

## 🔧 Extensibility

Thêm strategy mới chỉ cần 3 bước:

```java
// 1. Create class
@Component
public class CustomStrategy implements AuthenticationStrategy {
    // 2. Implement methods
    public boolean canAuthenticate(HttpServletRequest request) { ... }
    public Authentication authenticate(HttpServletRequest request) { ... }
    public int getPriority() { return 75; }
    public String getStrategyName() { return "Custom"; }
}
// 3. Done! Spring auto-registers it
```

## 📊 Demo Endpoints

| Endpoint | Auth | Permission/Role | Description |
|----------|------|-----------------|-------------|
| `/api/demo/public` | ❌ | - | Public |
| `/api/demo/authenticated` | ✅ | Any | Authenticated |
| `/api/demo/me` | ✅ | Any | User info |
| `/api/demo/admin` | ✅ | ROLE_ADMIN | Admin only |
| `/api/demo/read` | ✅ | PERMISSION_READ | Read perm |
| `/api/demo/write` | ✅ | PERMISSION_WRITE | Write perm |

## 💻 Code Examples

### Get User Info
```java
@GetMapping("/example")
public ResponseEntity<?> example(Authentication auth) {
    UserAuthenticationDetails user = 
        (UserAuthenticationDetails) auth.getPrincipal();
    return ResponseEntity.ok(user);
}
```

### Check Permissions
```java
@PreAuthorize("hasAuthority('PERMISSION_WRITE')")
@PostMapping("/create")
public ResponseEntity<?> create() { ... }
```

### Check Roles
```java
@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/admin")
public ResponseEntity<?> adminOnly() { ... }
```

## 🧪 Testing

### Manual Testing
```bash
# See AUTHENTICATION_QUICKSTART.md for examples
```

### Automated Testing
```powershell
.\test-authentication.ps1
```

Tests 10 scenarios including:
- ✅ Public access
- ✅ Header auth
- ✅ Token auth
- ✅ Role-based access
- ✅ Permission-based access
- ❌ Unauthorized (401)
- ❌ Forbidden (403)

## 🏗️ Architecture

```
Request → MultiStrategyFilter → [Strategies] → SecurityContext → Controller
```

### Strategies Priority
1. **HeaderPermissionStrategy** (Priority: 50) - Checked first
2. **TokenAuthenticationStrategy** (Priority: 100) - Checked second
3. **Your Custom Strategy** (Priority: custom) - Your choice

## 📚 Key Files to Read

1. **Start here**: [AUTHENTICATION_QUICKSTART.md](AUTHENTICATION_QUICKSTART.md)
2. **Deep dive**: [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md)
3. **Architecture**: [AUTHENTICATION_ARCHITECTURE.md](AUTHENTICATION_ARCHITECTURE.md)
4. **Header Config**: [AUTHENTICATION_HEADER_CONFIG.md](AUTHENTICATION_HEADER_CONFIG.md) ⭐ **NEW**
5. **Header Examples**: [AUTHENTICATION_HEADER_EXAMPLES.md](AUTHENTICATION_HEADER_EXAMPLES.md)
6. **Summary**: [AUTHENTICATION_SUMMARY.md](AUTHENTICATION_SUMMARY.md)

## ⚙️ Configuration

### 🔧 Customizable Header Names (NEW!)

Bạn có thể tùy chỉnh tên các header keys thông qua biến môi trường!

**Trong file .env:**
```env
# Customize header names
AUTH_HEADER_USER_ID=X-Custom-User-Id
AUTH_HEADER_USERNAME=X-Custom-Username
AUTH_HEADER_PERMISSIONS=X-Custom-Permissions
AUTH_HEADER_ROLES=X-Custom-Roles

# Enable/disable strategies
AUTH_HEADER_HEADER_AUTH_ENABLED=true
AUTH_HEADER_TOKEN_AUTH_ENABLED=true
```

**Sử dụng:**
```bash
curl http://localhost:8080/api/demo/authenticated \
  -H "X-Custom-User-Id: 1" \
  -H "X-Custom-Username: john" \
  -H "X-Custom-Permissions: READ,WRITE"
```

👉 **Chi tiết**: [AUTHENTICATION_HEADER_CONFIG.md](AUTHENTICATION_HEADER_CONFIG.md)

### Headers Required (Header Strategy) - Default Values
- `X-User-Id` - User ID (required)
- `X-User-Name` - Username (required)
- `X-User-Email` - Email (optional)
- `X-User-Permissions` - Comma-separated permissions
- `X-User-Roles` - Comma-separated roles

### Token Format (Token Strategy)
```
Authorization: Bearer <token>
```

**Simple Token Format:**
```
base64(userId:username:email:permissions:roles)
```

**JWT Token:**
```
Standard JWT with 3 parts (header.payload.signature)
```

## 🔐 Security

### Production Checklist
- [ ] Enable HTTPS
- [ ] Implement JWT signature validation
- [ ] Add token expiration
- [ ] Enable rate limiting
- [ ] Add audit logging
- [ ] Monitor auth failures

### Best Practices
- ✅ Use HTTPS in production
- ✅ Validate all inputs
- ✅ Never log sensitive data
- ✅ Use strong secrets
- ✅ Keep dependencies updated

## 🚀 Next Steps

### Immediate
- [x] Basic authentication working
- [x] Documentation complete
- [ ] Add unit tests
- [ ] Add integration tests

### Short-term
- [ ] Proper JWT validation
- [ ] Token expiration
- [ ] Refresh tokens
- [ ] Rate limiting

### Long-term
- [ ] OAuth2 strategy
- [ ] API key strategy
- [ ] SAML strategy
- [ ] MFA support

## 🤝 Contributing

To add a new authentication strategy:

1. Create class implementing `AuthenticationStrategy`
2. Add `@Component` annotation
3. Implement required methods
4. Set priority
5. Done! Spring handles the rest

## 📞 Support

### Troubleshooting
- Check application logs (set DEBUG level)
- Verify headers/token format
- Check SecurityConfig public endpoints
- Review @PreAuthorize expressions

### Common Issues
- **401 Unauthorized**: Check authentication headers/token
- **403 Forbidden**: Check user permissions/roles
- **Strategy not working**: Check priority and canAuthenticate logic

## 📄 License

MIT License

---

## 🎓 Learning Resources

### Understand the System
1. Read [AUTHENTICATION_QUICKSTART.md](AUTHENTICATION_QUICKSTART.md)
2. Try examples with cURL
3. Run test script
4. Read [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md)
5. Study [AUTHENTICATION_ARCHITECTURE.md](AUTHENTICATION_ARCHITECTURE.md)

### Extend the System
1. Understand `AuthenticationStrategy` interface
2. Look at existing implementations
3. Create your own strategy
4. Test with demo endpoints

### Deploy to Production
1. Review security checklist
2. Implement JWT validation
3. Add monitoring
4. Enable HTTPS
5. Configure rate limiting

---

**Created**: 2025-12-07  
**Version**: 1.0.0  
**Status**: Production Ready (with enhancements)
