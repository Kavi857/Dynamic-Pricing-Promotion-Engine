@echo off
REM ============================================
REM Promotion Engine - Automatic Startup Script
REM ============================================
REM This script starts all services in the correct order
REM ============================================

cd /d "%~dp0"

echo.
echo ============================================
echo Starting Promotion Engine Services...
echo ============================================
echo.

REM ============================================
REM STEP 1: Start MySQL
REM ============================================
echo [STEP 1] Starting MySQL Database...
docker ps | find "pe-mysql" >nul
if errorlevel 1 (
    echo   - MySQL not running, starting container...
    docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0
    echo   - Waiting 10 seconds for MySQL to fully start...
    timeout /t 10 /nobreak
) else (
    echo   - MySQL already running
)
echo.

REM ============================================
REM STEP 2: Start Eureka Server
REM ============================================
echo [STEP 2] Starting Eureka Server (Port 8761)...
echo   - This window will show Eureka logs
echo   - KEEP THIS WINDOW OPEN
echo.
start "Eureka Server" cmd /k "cd eureka-server && mvn clean spring-boot:run"
echo   - Waiting 15 seconds for Eureka to fully start...
timeout /t 15 /nobreak
echo.

REM ============================================
REM STEP 3: Start Product Service
REM ============================================
echo [STEP 3] Starting Product Service (Port 8081)...
start "Product Service" cmd /k "cd product-service && mvn clean spring-boot:run"
echo   - Waiting 10 seconds...
timeout /t 10 /nobreak
echo.

REM ============================================
REM STEP 4: Start Promotion Service
REM ============================================
echo [STEP 4] Starting Promotion Service (Port 8082)...
start "Promotion Service" cmd /k "cd promotion-service && mvn clean spring-boot:run"
echo   - Waiting 10 seconds...
timeout /t 10 /nobreak
echo.

REM ============================================
REM STEP 5: Start Order Service
REM ============================================
echo [STEP 5] Starting Order Service (Port 8084)...
start "Order Service" cmd /k "cd order-service && mvn clean spring-boot:run"
echo   - Waiting 10 seconds...
timeout /t 10 /nobreak
echo.

REM ============================================
REM STEP 6: Start API Gateway
REM ============================================
echo [STEP 6] Starting API Gateway (Port 8080)...
start "API Gateway" cmd /k "cd api-gateway && mvn clean spring-boot:run"
echo.

REM ============================================
REM VERIFICATION
REM ============================================
echo ============================================
echo ✓ All services started!
echo ============================================
echo.
echo Open your browser and visit:
echo   - Eureka Dashboard: http://localhost:8761/
echo   - API Gateway:      http://localhost:8080/
echo.
echo Services should show status: UP
echo ============================================
echo.
pause

