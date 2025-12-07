# Authentication Testing Guide - Windows Batch Script

## Tổng quan

File `test-authentication.bat` là script tự động test cả hai phương thức xác thực:
- ✅ Header-based Authentication
- ✅ Token-based Authentication (JWT/Simple Token)

## Cách sử dụng

### 1. Đảm bảo ứng dụng đang chạy

```bash
mvn spring-boot:run
```

Hoặc chạy trong terminal riêng.

### 2. Chạy test script

```cmd
test-authentication.bat
```

Hoặc double-click vào file `test-authentication.bat`.

## Test Cases

Script sẽ chạy 10 test cases:

### ✅ Test 1: Public Endpoint
- **Endpoint**: `GET /api/demo/public`
- **Auth**: None
- **Expected**: 200 OK
- **Purpose**: Verify public endpoint accessible without auth

### ✅ Test 2: Header-based Authentication
- **Endpoint**: `GET /api/demo/authenticated`
- **Auth**: Headers (X-User-Id, X-User-Name, etc.)
- **Expected**: 200 OK
- **Purpose**: Verify header authentication works

### ✅ Test 3: Token-based Authentication
- **Endpoint**: `GET /api/demo/authenticated`
- **Auth**: Bearer Token (Base64 encoded)
- **Expected**: 200 OK
- **Purpose**: Verify token authentication works

### ✅ Test 4: Get Current User Info
- **Endpoint**: `GET /api/demo/me`
- **Auth**: Headers
- **Expected**: 200 OK with user details
- **Purpose**: Verify user info retrieval

### ✅ Test 5: Admin Access (With Role)
- **Endpoint**: `GET /api/demo/admin`
- **Auth**: Headers with ADMIN role
- **Expected**: 200 OK
- **Purpose**: Verify role-based access control

### ❌ Test 6: Admin Access (Without Role)
- **Endpoint**: `GET /api/demo/admin`
- **Auth**: Headers with USER role
- **Expected**: 403 Forbidden
- **Purpose**: Verify role-based denial

### ✅ Test 7: READ Permission
- **Endpoint**: `GET /api/demo/read`
- **Auth**: Headers with READ permission
- **Expected**: 200 OK
- **Purpose**: Verify permission-based access

### ✅ Test 8: WRITE Permission
- **Endpoint**: `GET /api/demo/write`
- **Auth**: Headers with WRITE permission
- **Expected**: 200 OK
- **Purpose**: Verify permission-based access

### ❌ Test 9: WRITE Without Permission
- **Endpoint**: `GET /api/demo/write`
- **Auth**: Headers with only READ permission
- **Expected**: 403 Forbidden
- **Purpose**: Verify permission-based denial

### ❌ Test 10: No Authentication
- **Endpoint**: `GET /api/demo/authenticated`
- **Auth**: None
- **Expected**: 401 Unauthorized
- **Purpose**: Verify authentication requirement

## Output Format

```
========================================
Multi-Strategy Authentication Testing
========================================

Base URL: http://localhost:8080

========================================
Test 1: Public Endpoint (No Auth)
========================================
Request: GET /api/demo/public
Expected: 200 OK

{"message":"This is a public endpoint","authenticated":false}
HTTP Status: 200

[PASS] Public endpoint accessible

========================================
Test 2: Header-based Authentication
========================================
Request: GET /api/demo/authenticated
Headers:
  X-User-Id: 1
  X-User-Name: john_doe
  X-User-Email: john@example.com
  X-User-Permissions: READ,WRITE,DELETE
  X-User-Roles: USER,ADMIN
Expected: 200 OK

{"message":"Successfully authenticated","authenticated":true,...}
HTTP Status: 200

[PASS] Header authentication successful

...

========================================
Test Summary
========================================
Total Tests: 10
Passed: 10
Failed: 0

All tests passed!
```

## Customization

### Test với Custom Headers

Nếu bạn đã customize header names trong `.env`:

```env
AUTH_HEADER_USER_ID=X-Custom-User-Id
AUTH_HEADER_USERNAME=X-Custom-Username
```

Cập nhật script:

```batch
REM Line ~50
curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-Custom-User-Id: 1" ^
  -H "X-Custom-Username: john_doe" ^
  ...
```

### Test với Different Base URL

```batch
REM Line ~5
set BASE_URL=http://your-server:8080
```

### Add More Tests

Thêm test case mới:

```batch
echo ========================================
echo Test 11: Your Custom Test
echo ========================================
echo Request: GET /api/demo/your-endpoint
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 1" ^
  -H "X-User-Name: test" ^
  "%BASE_URL%/api/demo/your-endpoint"
echo.
if %ERRORLEVEL%==0 (
    echo [PASS] Your test passed
    set /a PASSED+=1
) else (
    echo [FAIL] Your test failed
    set /a FAILED+=1
)
echo.
```

## Troubleshooting

### Issue: curl not found

**Solution**: Install curl for Windows
- Download from: https://curl.se/windows/
- Or install via chocolatey: `choco install curl`

### Issue: Application not running

**Solution**: Start the application first
```bash
mvn spring-boot:run
```

### Issue: Connection refused

**Solution**: Check if application is running on correct port
```bash
# Check port 8080
netstat -ano | findstr :8080
```

### Issue: All tests fail

**Solution**: 
1. Check application logs
2. Verify authentication is enabled in `.env`
3. Check SecurityConfig

## CI/CD Integration

### GitHub Actions

```yaml
- name: Run Authentication Tests
  run: |
    mvn spring-boot:run &
    sleep 30
    ./test-authentication.bat
```

### Jenkins

```groovy
stage('Test Authentication') {
    steps {
        bat 'start /B mvn spring-boot:run'
        sleep 30
        bat 'test-authentication.bat'
    }
}
```

## Advanced Usage

### Run Specific Tests

Modify script to comment out unwanted tests:

```batch
REM echo ========================================
REM echo Test 1: Public Endpoint (No Auth)
REM echo ========================================
REM ... (comment out entire test)
```

### Save Output to File

```cmd
test-authentication.bat > test-results.txt 2>&1
```

### Run with Different Configurations

```cmd
REM Test with header auth only
set AUTH_HEADER_HEADER_AUTH_ENABLED=true
set AUTH_HEADER_TOKEN_AUTH_ENABLED=false
test-authentication.bat

REM Test with token auth only
set AUTH_HEADER_HEADER_AUTH_ENABLED=false
set AUTH_HEADER_TOKEN_AUTH_ENABLED=true
test-authentication.bat
```

## Related Files

- [test-authentication.ps1](test-authentication.ps1) - PowerShell version (more features)
- [AUTHENTICATION_GUIDE.md](AUTHENTICATION_GUIDE.md) - Full authentication guide
- [AUTHENTICATION_QUICKSTART.md](AUTHENTICATION_QUICKSTART.md) - Quick start guide

## Notes

- Script requires `curl` to be installed
- Application must be running before executing script
- Default base URL is `http://localhost:8080`
- Tests both success and failure scenarios
- Color output may not work in all terminals
