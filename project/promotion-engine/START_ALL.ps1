# ============================================
# Promotion Engine - Startup Script (PowerShell)
# ============================================
# Usage: .\START_ALL.ps1
# ============================================

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "Starting Promotion Engine Services..." -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Get script directory
$scriptDir = Split-Path -Parent -Path $MyInvocation.MyCommand.Definition
Set-Location $scriptDir

# ============================================
# STEP 1: Verify/Start MySQL
# ============================================
Write-Host "[STEP 1] Checking MySQL Database..." -ForegroundColor Green

$mysqlRunning = docker ps | Select-String "pe-mysql"
if (-not $mysqlRunning) {
    Write-Host "  - Starting MySQL container..." -ForegroundColor Yellow
    docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0 | Out-Null
    Write-Host "  - Waiting 10 seconds for MySQL to start..." -ForegroundColor Yellow
    Start-Sleep -Seconds 10
} else {
    Write-Host "  - MySQL already running" -ForegroundColor Green
}
Write-Host ""

# ============================================
# STEP 2: Start Eureka Server
# ============================================
Write-Host "[STEP 2] Starting Eureka Server (Port 8761)..." -ForegroundColor Green
Write-Host "  - Opening new terminal window..." -ForegroundColor Yellow
Start-Process -FilePath "cmd.exe" -ArgumentList "/k cd `"$scriptDir\eureka-server`" && mvn clean spring-boot:run" -WindowStyle Normal
Write-Host "  - Waiting 15 seconds for Eureka to start..." -ForegroundColor Yellow
Start-Sleep -Seconds 15
Write-Host ""

# ============================================
# STEP 3: Start Product Service
# ============================================
Write-Host "[STEP 3] Starting Product Service (Port 8081)..." -ForegroundColor Green
Start-Process -FilePath "cmd.exe" -ArgumentList "/k cd `"$scriptDir\product-service`" && mvn clean spring-boot:run" -WindowStyle Normal
Write-Host "  - Waiting 10 seconds..." -ForegroundColor Yellow
Start-Sleep -Seconds 10
Write-Host ""

# ============================================
# STEP 4: Start Promotion Service
# ============================================
Write-Host "[STEP 4] Starting Promotion Service (Port 8082)..." -ForegroundColor Green
Start-Process -FilePath "cmd.exe" -ArgumentList "/k cd `"$scriptDir\promotion-service`" && mvn clean spring-boot:run" -WindowStyle Normal
Write-Host "  - Waiting 10 seconds..." -ForegroundColor Yellow
Start-Sleep -Seconds 10
Write-Host ""

# ============================================
# STEP 5: Start Order Service
# ============================================
Write-Host "[STEP 5] Starting Order Service (Port 8084)..." -ForegroundColor Green
Start-Process -FilePath "cmd.exe" -ArgumentList "/k cd `"$scriptDir\order-service`" && mvn clean spring-boot:run" -WindowStyle Normal
Write-Host "  - Waiting 10 seconds..." -ForegroundColor Yellow
Start-Sleep -Seconds 10
Write-Host ""

# ============================================
# STEP 6: Start API Gateway
# ============================================
Write-Host "[STEP 6] Starting API Gateway (Port 8080)..." -ForegroundColor Green
Start-Process -FilePath "cmd.exe" -ArgumentList "/k cd `"$scriptDir\api-gateway`" && mvn clean spring-boot:run" -WindowStyle Normal
Write-Host ""

# ============================================
# VERIFICATION
# ============================================
Write-Host "============================================" -ForegroundColor Cyan
Write-Host "✓ All services started!" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Open your browser and visit:" -ForegroundColor Yellow
Write-Host "  - Eureka Dashboard: http://localhost:8761/" -ForegroundColor White
Write-Host "  - API Gateway:      http://localhost:8080/" -ForegroundColor White
Write-Host ""
Write-Host "Services should show status: UP" -ForegroundColor Green
Write-Host ""
Write-Host "Waiting for services to fully initialize..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

Write-Host ""
Write-Host "Opening Eureka Dashboard in browser..." -ForegroundColor Cyan
Start-Process "http://localhost:8761/"

Write-Host ""
Write-Host "All done! Check the browser and service windows for details." -ForegroundColor Green

