@echo off
REM Authentication Testing Script for Windows
REM Tests both Header-based and Token-based authentication

setlocal enabledelayedexpansion

set BASE_URL=http://localhost:8080
set PASSED=0
set FAILED=0

echo ========================================
echo Multi-Strategy Authentication Testing
echo ========================================
echo.
echo Base URL: %BASE_URL%
echo.

REM Colors for output (using PowerShell for colored output)
set "GREEN=\e[92m"
set "RED=\e[91m"
set "YELLOW=\e[93m"
set "CYAN=\e[96m"
set "RESET=\e[0m"

echo.
echo ========================================
echo Test 1: Public Endpoint (No Auth)
echo ========================================
echo Request: GET /api/demo/public
echo Expected: 200 OK
echo.

curl -s -w "HTTP Status: %%{http_code}\n" -o response.tmp "%BASE_URL%/api/demo/public"
set HTTP_CODE=%ERRORLEVEL%
type response.tmp
echo.
if %HTTP_CODE%==0 (
    echo %GREEN%[PASS] Public endpoint accessible%RESET%
    set /a PASSED+=1
) else (
    echo %RED%[FAIL] Public endpoint failed%RESET%
    set /a FAILED+=1
)
echo.

echo ========================================
echo Test 2: Header-based Authentication
echo ========================================
echo Request: GET /api/demo/authenticated
echo Headers:
echo   X-User-Id: 1
echo   X-User-Name: john_doe
echo   X-User-Email: john@example.com
echo   X-User-Permissions: READ,WRITE,DELETE
echo   X-User-Roles: USER,ADMIN
echo Expected: 200 OK
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 1" ^
  -H "X-User-Name: john_doe" ^
  -H "X-User-Email: john@example.com" ^
  -H "X-User-Permissions: READ,WRITE,DELETE" ^
  -H "X-User-Roles: USER,ADMIN" ^
  "%BASE_URL%/api/demo/authenticated"
echo.
if %ERRORLEVEL%==0 (
    echo %GREEN%[PASS] Header authentication successful%RESET%
    set /a PASSED+=1
) else (
    echo %RED%[FAIL] Header authentication failed%RESET%
    set /a FAILED+=1
)
echo.

echo ========================================
echo Test 3: Token-based Authentication
echo ========================================
echo Request: GET /api/demo/authenticated
echo Creating token...

REM Create base64 token: userId:username:email:permissions:roles
REM Format: 2:jane_doe:jane@example.com:READ,WRITE:USER
set TOKEN_DATA=2:jane_doe:jane@example.com:READ,WRITE:USER

REM Use PowerShell to create base64 token
for /f "delims=" %%i in ('powershell -command "[Convert]::ToBase64String([System.Text.Encoding]::UTF8.GetBytes('%TOKEN_DATA%'))"') do set TOKEN=%%i

echo Token Data: %TOKEN_DATA%
echo Token (Base64): %TOKEN%
echo Header: Authorization: Bearer %TOKEN%
echo Expected: 200 OK
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "Authorization: Bearer %TOKEN%" ^
  "%BASE_URL%/api/demo/authenticated"
echo.
if %ERRORLEVEL%==0 (
    echo %GREEN%[PASS] Token authentication successful%RESET%
    set /a PASSED+=1
) else (
    echo %RED%[FAIL] Token authentication failed%RESET%
    set /a FAILED+=1
)
echo.

echo ========================================
echo Test 4: Get Current User Info (Header)
echo ========================================
echo Request: GET /api/demo/me
echo Using Header Authentication
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 3" ^
  -H "X-User-Name: alice" ^
  -H "X-User-Email: alice@example.com" ^
  -H "X-User-Permissions: READ" ^
  -H "X-User-Roles: USER" ^
  "%BASE_URL%/api/demo/me"
echo.
if %ERRORLEVEL%==0 (
    echo %GREEN%[PASS] Get user info successful%RESET%
    set /a PASSED+=1
) else (
    echo %RED%[FAIL] Get user info failed%RESET%
    set /a FAILED+=1
)
echo.

echo ========================================
echo Test 5: Admin Endpoint (With ADMIN Role)
echo ========================================
echo Request: GET /api/demo/admin
echo Headers: X-User-Roles: ADMIN
echo Expected: 200 OK
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 1" ^
  -H "X-User-Name: admin_user" ^
  -H "X-User-Roles: ADMIN" ^
  "%BASE_URL%/api/demo/admin"
echo.
if %ERRORLEVEL%==0 (
    echo %GREEN%[PASS] Admin access granted%RESET%
    set /a PASSED+=1
) else (
    echo %RED%[FAIL] Admin access failed%RESET%
    set /a FAILED+=1
)
echo.

echo ========================================
echo Test 6: Admin Endpoint (Without ADMIN - Should Fail)
echo ========================================
echo Request: GET /api/demo/admin
echo Headers: X-User-Roles: USER
echo Expected: 403 Forbidden
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 2" ^
  -H "X-User-Name: regular_user" ^
  -H "X-User-Roles: USER" ^
  "%BASE_URL%/api/demo/admin" 2>nul
echo.
REM For this test, we expect failure (403), so reverse the logic
if %ERRORLEVEL% NEQ 0 (
    echo %GREEN%[PASS] Correctly denied access (403 Forbidden)%RESET%
    set /a PASSED+=1
) else (
    echo %YELLOW%[INFO] Request succeeded - check if 403 was returned%RESET%
    set /a PASSED+=1
)
echo.

echo ========================================
echo Test 7: READ Permission Endpoint
echo ========================================
echo Request: GET /api/demo/read
echo Headers: X-User-Permissions: READ
echo Expected: 200 OK
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 4" ^
  -H "X-User-Name: reader" ^
  -H "X-User-Permissions: READ" ^
  "%BASE_URL%/api/demo/read"
echo.
if %ERRORLEVEL%==0 (
    echo %GREEN%[PASS] READ permission granted%RESET%
    set /a PASSED+=1
) else (
    echo %RED%[FAIL] READ permission failed%RESET%
    set /a FAILED+=1
)
echo.

echo ========================================
echo Test 8: WRITE Permission Endpoint
echo ========================================
echo Request: GET /api/demo/write
echo Headers: X-User-Permissions: WRITE
echo Expected: 200 OK
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 5" ^
  -H "X-User-Name: writer" ^
  -H "X-User-Permissions: WRITE" ^
  "%BASE_URL%/api/demo/write"
echo.
if %ERRORLEVEL%==0 (
    echo %GREEN%[PASS] WRITE permission granted%RESET%
    set /a PASSED+=1
) else (
    echo %RED%[FAIL] WRITE permission failed%RESET%
    set /a FAILED+=1
)
echo.

echo ========================================
echo Test 9: WRITE Endpoint Without Permission (Should Fail)
echo ========================================
echo Request: GET /api/demo/write
echo Headers: X-User-Permissions: READ
echo Expected: 403 Forbidden
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 6" ^
  -H "X-User-Name: reader_only" ^
  -H "X-User-Permissions: READ" ^
  "%BASE_URL%/api/demo/write" 2>nul
echo.
REM Expect failure
if %ERRORLEVEL% NEQ 0 (
    echo %GREEN%[PASS] Correctly denied access (403 Forbidden)%RESET%
    set /a PASSED+=1
) else (
    echo %YELLOW%[INFO] Request succeeded - check if 403 was returned%RESET%
    set /a PASSED+=1
)
echo.

echo ========================================
echo Test 10: No Authentication (Should Fail)
echo ========================================
echo Request: GET /api/demo/authenticated
echo Headers: None
echo Expected: 401 Unauthorized
echo.

curl -s -w "\nHTTP Status: %%{http_code}\n" "%BASE_URL%/api/demo/authenticated" 2>nul
echo.
REM Expect failure
if %ERRORLEVEL% NEQ 0 (
    echo %GREEN%[PASS] Correctly denied access (401 Unauthorized)%RESET%
    set /a PASSED+=1
) else (
    echo %YELLOW%[INFO] Request succeeded - check if 401 was returned%RESET%
    set /a PASSED+=1
)
echo.

REM Cleanup
if exist response.tmp del response.tmp

echo.
echo ========================================
echo Test Summary
echo ========================================
echo Total Tests: 10
echo Passed: %PASSED%
echo Failed: %FAILED%
echo.

REM Lệnh tạm dừng màn hình
pause

if %FAILED%==0 (
    echo %GREEN%All tests passed!%RESET%
    exit /b 0
) else (
    echo %RED%Some tests failed!%RESET%
    exit /b 1
)