# Backend Connection Test for ASPIREBRIDGE Android App
# Tests if the backend API is accessible

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "ASPIREBRIDGE Backend Connection Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Backend URL from AppConfig.kt
$BASE_URL = "http://192.168.1.6:5000"
$API_URL = "$BASE_URL/api"

Write-Host "Testing backend at: $BASE_URL" -ForegroundColor Yellow
Write-Host ""

# Test 1: Check if server is reachable
Write-Host "[1/3] Testing server connectivity..." -ForegroundColor Green
try {
    $response = Invoke-WebRequest -Uri $BASE_URL -Method GET -TimeoutSec 5 -ErrorAction Stop
    Write-Host "SUCCESS: Server is reachable!" -ForegroundColor Green
    Write-Host "  Status Code: $($response.StatusCode)" -ForegroundColor Gray
}
catch {
    Write-Host "FAILED: Server is NOT reachable!" -ForegroundColor Red
    Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    Write-Host "Possible issues:" -ForegroundColor Yellow
    Write-Host "  1. Backend server is not running" -ForegroundColor Yellow
    Write-Host "  2. IP address changed (current: 192.168.1.6)" -ForegroundColor Yellow
    Write-Host "  3. Firewall blocking port 5000" -ForegroundColor Yellow
    Write-Host "  4. Not on the same WiFi network" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    exit 1
}

Write-Host ""

# Test 2: Check API health endpoint
Write-Host "[2/3] Testing API endpoint..." -ForegroundColor Green
try {
    $healthResponse = Invoke-WebRequest -Uri "$API_URL/" -Method GET -TimeoutSec 5 -ErrorAction Stop
    Write-Host "SUCCESS: API is responding!" -ForegroundColor Green
    Write-Host "  Status Code: $($healthResponse.StatusCode)" -ForegroundColor Gray
}
catch {
    Write-Host "WARNING: API endpoint returned error" -ForegroundColor Yellow
    Write-Host "  This might be normal if health check isn't implemented" -ForegroundColor Gray
}

Write-Host ""

# Test 3: Check network info
Write-Host "[3/3] Checking your network configuration..." -ForegroundColor Green
try {
    $ipConfig = Get-NetIPAddress -AddressFamily IPv4 -ErrorAction Stop | Where-Object { 
        $_.InterfaceAlias -like "*Wi-Fi*" -or $_.InterfaceAlias -like "*Ethernet*" 
    }

    if ($ipConfig) {
        foreach ($ip in $ipConfig) {
            Write-Host "  Interface: $($ip.InterfaceAlias)" -ForegroundColor Gray
            Write-Host "  Your IP: $($ip.IPAddress)" -ForegroundColor Gray
        }
        
        Write-Host ""
        $currentIP = $ipConfig[0].IPAddress
        if ($currentIP -ne "192.168.1.6") {
            Write-Host "WARNING: Your current IP doesn't match the configured IP!" -ForegroundColor Yellow
            Write-Host "  Configured in app: 192.168.1.6" -ForegroundColor Yellow
            Write-Host "  Your actual IP: $currentIP" -ForegroundColor Yellow
            Write-Host ""
            Write-Host "  Update AppConfig.kt line 19 with: const val BASE_URL = `"http://$currentIP:5000/api/`"" -ForegroundColor Cyan
        }
        else {
            Write-Host "SUCCESS: IP address matches configuration!" -ForegroundColor Green
        }
    }
}
catch {
    Write-Host "Could not check network configuration" -ForegroundColor Gray
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Backend Status Summary:" -ForegroundColor White
Write-Host "  Backend URL: $BASE_URL" -ForegroundColor Gray
Write-Host "  API Base: $API_URL" -ForegroundColor Gray
Write-Host ""
Write-Host "If server is reachable, your Android app should work!" -ForegroundColor Green
Write-Host ""
