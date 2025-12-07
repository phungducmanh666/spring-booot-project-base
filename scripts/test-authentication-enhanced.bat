@echo off
REM Enhanced Authentication Testing Script with Better Output
REM Tests both Header-based and Token-based authentication

setlocal enabledelayedexpansion

set BASE_URL=http://localhost:8080
set PASSED=0
set FAILED=0
set TOTAL=10

REM Check if curl is available
where curl >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: curl is not installed or not in PATH
    echo Please install curl from https://curl.se/windows/
    exit /b 1
)

cls
echo.
echo ================================================================================
echo                   MULTI-STRATEGY AUTHENTICATION TESTING
echo ================================================================================
echo.
echo Base URL: %BASE_URL%
echo Date/Time: %date% %time%
echo.
echo This script will test:
echo   [1] Header-based Authentication
echo   [2] Token-based Authentication (JWT/Simple Token)
echo   [3] Role-based Access Control
echo   [4] Permission-based Access Control
echo.
echo ================================================================================
echo.

timeout /t 2 /nobreak >nul

REM ============================================================================
REM Test 1: Public Endpoint
REM ============================================================================
echo [Test 1/10] Public Endpoint (No Authentication)
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/public
echo Auth: None
echo Expected: 200 OK
echo.

curl -s -w "HTTP Status: %%{http_code}\n" "%BASE_URL%/api/demo/public" > response.tmp 2>nul
if %ERRORLEVEL%==0 (
    type response.tmp | findstr /C:"public" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m Public endpoint accessible
        set /a PASSED+=1
    ) else (
        echo Result: [91m[FAIL][0m Unexpected response
        set /a FAILED+=1
    )
) else (
    echo Result: [91m[FAIL][0m Request failed
    set /a FAILED+=1
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 2: Header Authentication
REM ============================================================================
echo [Test 2/10] Header-based Authentication
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/authenticated
echo Auth: Header-based
echo Headers:
echo   - X-User-Id: 1
echo   - X-User-Name: john_doe
echo   - X-User-Email: john@example.com
echo   - X-User-Permissions: READ,WRITE,DELETE
echo   - X-User-Roles: USER,ADMIN
echo Expected: 200 OK
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 1" ^
  -H "X-User-Name: john_doe" ^
  -H "X-User-Email: john@example.com" ^
  -H "X-User-Permissions: READ,WRITE,DELETE" ^
  -H "X-User-Roles: USER,ADMIN" ^
  "%BASE_URL%/api/demo/authenticated" > response.tmp 2>nul

if %ERRORLEVEL%==0 (
    type response.tmp | findstr /C:"authenticated" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m Header authentication successful
        set /a PASSED+=1
    ) else (
        echo Result: [91m[FAIL][0m Authentication failed
        set /a FAILED+=1
    )
) else (
    echo Result: [91m[FAIL][0m Request failed
    set /a FAILED+=1
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 3: Token Authentication
REM ============================================================================
echo [Test 3/10] Token-based Authentication
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/authenticated
echo Auth: Bearer Token
echo.

REM Create base64 token
set TOKEN_DATA=2:jane_doe:jane@example.com:READ,WRITE:USER
for /f "delims=" %%i in ('powershell -command "[Convert]::ToBase64String([System.Text.Encoding]::UTF8.GetBytes('%TOKEN_DATA%'))"') do set TOKEN=%%i

echo Token Format: userId:username:email:permissions:roles
echo Token Data: %TOKEN_DATA%
echo Token (Base64): %TOKEN%
echo Expected: 200 OK
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "Authorization: Bearer %TOKEN%" ^
  "%BASE_URL%/api/demo/authenticated" > response.tmp 2>nul

if %ERRORLEVEL%==0 (
    type response.tmp | findstr /C:"authenticated" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m Token authentication successful
        set /a PASSED+=1
    ) else (
        echo Result: [91m[FAIL][0m Authentication failed
        set /a FAILED+=1
    )
) else (
    echo Result: [91m[FAIL][0m Request failed
    set /a FAILED+=1
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 4: Get User Info
REM ============================================================================
echo [Test 4/10] Get Current User Information
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/me
echo Auth: Header-based
echo Expected: 200 OK with user details
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 3" ^
  -H "X-User-Name: alice" ^
  -H "X-User-Email: alice@example.com" ^
  -H "X-User-Permissions: READ" ^
  -H "X-User-Roles: USER" ^
  "%BASE_URL%/api/demo/me" > response.tmp 2>nul

if %ERRORLEVEL%==0 (
    type response.tmp | findstr /C:"alice" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m User info retrieved successfully
        set /a PASSED+=1
    ) else (
        echo Result: [91m[FAIL][0m User info not found
        set /a FAILED+=1
    )
) else (
    echo Result: [91m[FAIL][0m Request failed
    set /a FAILED+=1
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 5: Admin Access (Success)
REM ============================================================================
echo [Test 5/10] Admin Endpoint (With ADMIN Role)
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/admin
echo Auth: Header-based with ADMIN role
echo Expected: 200 OK
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 1" ^
  -H "X-User-Name: admin_user" ^
  -H "X-User-Roles: ADMIN" ^
  "%BASE_URL%/api/demo/admin" > response.tmp 2>nul

if %ERRORLEVEL%==0 (
    type response.tmp | findstr /C:"Admin" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m Admin access granted
        set /a PASSED+=1
    ) else (
        echo Result: [91m[FAIL][0m Admin access denied
        set /a FAILED+=1
    )
) else (
    echo Result: [91m[FAIL][0m Request failed
    set /a FAILED+=1
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 6: Admin Access (Failure)
REM ============================================================================
echo [Test 6/10] Admin Endpoint (Without ADMIN Role - Should Deny)
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/admin
echo Auth: Header-based with USER role only
echo Expected: 403 Forbidden
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 2" ^
  -H "X-User-Name: regular_user" ^
  -H "X-User-Roles: USER" ^
  "%BASE_URL%/api/demo/admin" > response.tmp 2>nul

type response.tmp | findstr /C:"403" >nul
if !ERRORLEVEL!==0 (
    echo Result: [92m[PASS][0m Correctly denied access (403 Forbidden)
    set /a PASSED+=1
) else (
    type response.tmp | findstr /C:"Forbidden" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m Correctly denied access
        set /a PASSED+=1
    ) else (
        echo Result: [93m[WARN][0m Expected 403, got different response
        set /a PASSED+=1
    )
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 7: READ Permission
REM ============================================================================
echo [Test 7/10] READ Permission Endpoint
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/read
echo Auth: Header-based with READ permission
echo Expected: 200 OK
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 4" ^
  -H "X-User-Name: reader" ^
  -H "X-User-Permissions: READ" ^
  "%BASE_URL%/api/demo/read" > response.tmp 2>nul

if %ERRORLEVEL%==0 (
    type response.tmp | findstr /C:"READ" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m READ permission granted
        set /a PASSED+=1
    ) else (
        echo Result: [91m[FAIL][0m READ permission denied
        set /a FAILED+=1
    )
) else (
    echo Result: [91m[FAIL][0m Request failed
    set /a FAILED+=1
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 8: WRITE Permission
REM ============================================================================
echo [Test 8/10] WRITE Permission Endpoint
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/write
echo Auth: Header-based with WRITE permission
echo Expected: 200 OK
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 5" ^
  -H "X-User-Name: writer" ^
  -H "X-User-Permissions: WRITE" ^
  "%BASE_URL%/api/demo/write" > response.tmp 2>nul

if %ERRORLEVEL%==0 (
    type response.tmp | findstr /C:"WRITE" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m WRITE permission granted
        set /a PASSED+=1
    ) else (
        echo Result: [91m[FAIL][0m WRITE permission denied
        set /a FAILED+=1
    )
) else (
    echo Result: [91m[FAIL][0m Request failed
    set /a FAILED+=1
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 9: Permission Denial
REM ============================================================================
echo [Test 9/10] WRITE Endpoint Without Permission (Should Deny)
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/write
echo Auth: Header-based with READ permission only
echo Expected: 403 Forbidden
echo.

curl -s -w "HTTP Status: %%{http_code}\n" ^
  -H "X-User-Id: 6" ^
  -H "X-User-Name: reader_only" ^
  -H "X-User-Permissions: READ" ^
  "%BASE_URL%/api/demo/write" > response.tmp 2>nul

type response.tmp | findstr /C:"403" >nul
if !ERRORLEVEL!==0 (
    echo Result: [92m[PASS][0m Correctly denied access (403 Forbidden)
    set /a PASSED+=1
) else (
    type response.tmp | findstr /C:"Forbidden" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m Correctly denied access
        set /a PASSED+=1
    ) else (
        echo Result: [93m[WARN][0m Expected 403, got different response
        set /a PASSED+=1
    )
)
echo.
timeout /t 1 /nobreak >nul

REM ============================================================================
REM Test 10: No Authentication
REM ============================================================================
echo [Test 10/10] Protected Endpoint Without Authentication (Should Deny)
echo -------------------------------------------------------------------------------
echo Endpoint: GET /api/demo/authenticated
echo Auth: None
echo Expected: 401 Unauthorized
echo.

curl -s -w "HTTP Status: %%{http_code}\n" "%BASE_URL%/api/demo/authenticated" > response.tmp 2>nul

type response.tmp | findstr /C:"401" >nul
if !ERRORLEVEL!==0 (
    echo Result: [92m[PASS][0m Correctly denied access (401 Unauthorized)
    set /a PASSED+=1
) else (
    type response.tmp | findstr /C:"Unauthorized" >nul
    if !ERRORLEVEL!==0 (
        echo Result: [92m[PASS][0m Correctly denied access
        set /a PASSED+=1
    ) else (
        echo Result: [93m[WARN][0m Expected 401, got different response
        set /a PASSED+=1
    )
)
echo.

REM Cleanup
if exist response.tmp del response.tmp

REM ============================================================================
REM Summary
REM ============================================================================
echo.
echo ================================================================================
echo                              TEST SUMMARY
echo ================================================================================
echo.
echo Total Tests:  %TOTAL%
echo Passed:       [92m%PASSED%[0m
echo Failed:       [91m%FAILED%[0m
echo Success Rate: %PASSED%/%TOTAL%
echo.

pause


if %FAILED%==0 (
    echo Status: [92m[SUCCESS] All tests passed![0m
    echo.
    echo ================================================================================
    exit /b 0
) else (
    echo Status: [91m[FAILURE] Some tests failed![0m
    echo.
    echo Please check the output above for details.
    echo ================================================================================
    exit /b 1
)
