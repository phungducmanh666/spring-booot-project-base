# Authentication Testing Script
# This script demonstrates how to test the multi-strategy authentication system

$baseUrl = "http://localhost:8080"

Write-Host "=== Multi-Strategy Authentication Testing ===" -ForegroundColor Cyan
Write-Host ""

# Test 1: Public endpoint (no authentication)
Write-Host "Test 1: Public Endpoint (No Authentication)" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/public"
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/public" -Method Get
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 2: Header-based authentication
Write-Host "Test 2: Header-based Authentication" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/authenticated"
Write-Host "Headers: X-User-Id, X-User-Name, X-User-Email, X-User-Permissions, X-User-Roles"
try {
    $headers = @{
        "X-User-Id" = "1"
        "X-User-Name" = "john_doe"
        "X-User-Email" = "john@example.com"
        "X-User-Permissions" = "READ,WRITE,DELETE"
        "X-User-Roles" = "USER,ADMIN"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/authenticated" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 3: Token-based authentication (Simple token)
Write-Host "Test 3: Token-based Authentication (Simple Token)" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/authenticated"
Write-Host "Creating token: userId:username:email:permissions:roles"

# Create simple token
$tokenData = "2:jane_doe:jane@example.com:READ,WRITE:USER"
$bytes = [System.Text.Encoding]::UTF8.GetBytes($tokenData)
$token = [Convert]::ToBase64String($bytes)

Write-Host "Token: $token"
try {
    $headers = @{
        "Authorization" = "Bearer $token"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/authenticated" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 4: Get current user info (Header auth)
Write-Host "Test 4: Get Current User Info (Header Auth)" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/me"
try {
    $headers = @{
        "X-User-Id" = "3"
        "X-User-Name" = "alice"
        "X-User-Email" = "alice@example.com"
        "X-User-Permissions" = "READ"
        "X-User-Roles" = "USER"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/me" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 5: Admin endpoint (with ADMIN role)
Write-Host "Test 5: Admin Endpoint (With ADMIN Role)" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/admin"
try {
    $headers = @{
        "X-User-Id" = "1"
        "X-User-Name" = "admin_user"
        "X-User-Roles" = "ADMIN"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/admin" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 6: Admin endpoint (without ADMIN role - should fail)
Write-Host "Test 6: Admin Endpoint (Without ADMIN Role - Should Fail)" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/admin"
try {
    $headers = @{
        "X-User-Id" = "2"
        "X-User-Name" = "regular_user"
        "X-User-Roles" = "USER"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/admin" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Expected Error (403 Forbidden):" -ForegroundColor Magenta
    Write-Host $_.Exception.Message
}
Write-Host ""

# Test 7: READ permission endpoint
Write-Host "Test 7: READ Permission Endpoint" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/read"
try {
    $headers = @{
        "X-User-Id" = "4"
        "X-User-Name" = "reader"
        "X-User-Permissions" = "READ"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/read" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 8: WRITE permission endpoint
Write-Host "Test 8: WRITE Permission Endpoint" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/write"
try {
    $headers = @{
        "X-User-Id" = "5"
        "X-User-Name" = "writer"
        "X-User-Permissions" = "WRITE"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/write" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}
Write-Host ""

# Test 9: WRITE permission endpoint without permission (should fail)
Write-Host "Test 9: WRITE Permission Endpoint (Without Permission - Should Fail)" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/write"
try {
    $headers = @{
        "X-User-Id" = "6"
        "X-User-Name" = "reader_only"
        "X-User-Permissions" = "READ"
    }
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/write" -Method Get -Headers $headers
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Expected Error (403 Forbidden):" -ForegroundColor Magenta
    Write-Host $_.Exception.Message
}
Write-Host ""

# Test 10: No authentication (should fail)
Write-Host "Test 10: Protected Endpoint Without Authentication (Should Fail)" -ForegroundColor Yellow
Write-Host "Request: GET /api/demo/authenticated"
try {
    $response = Invoke-RestMethod -Uri "$baseUrl/api/demo/authenticated" -Method Get
    Write-Host "Response:" -ForegroundColor Green
    $response | ConvertTo-Json
} catch {
    Write-Host "Expected Error (401 Unauthorized):" -ForegroundColor Magenta
    Write-Host $_.Exception.Message
}
Write-Host ""

Write-Host "=== Testing Complete ===" -ForegroundColor Cyan
