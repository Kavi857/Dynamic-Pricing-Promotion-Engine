# 🔧 Fix for "Cannot execute request on any known server" Error

## ❌ Problem
```
com.netflix.discovery.shared.transport.TransportException: 
Cannot execute request on any known server
```

## ✅ Solution

The error means **Eureka Server is not running**. The microservice tried to register but couldn't connect.

### Option 1: Start Services in Correct Order (RECOMMENDED)

#### Step 1: Start MySQL
```powershell
# Using Docker
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0
```

#### Step 2: Start Eureka Server FIRST
```powershell
cd "C:\Users\Kavi.bharathi\Downloads\project-bolt-sb1-z6hmcgun (1)\project\promotion-engine\eureka-server"
mvn spring-boot:run
```

**Wait for:**
```
Tomcat started on port(s): 8761 (http) with context path ''
```

#### Step 3: Start Product Service (or any other service)
In a new PowerShell terminal:
```powershell
cd "C:\Users\Kavi.bharathi\Downloads\project-bolt-sb1-z6hmcgun (1)\project\promotion-engine\product-service"
mvn spring-boot:run
```

The service should now start successfully!

### Option 2: Use Docker Compose (EASIEST)

```powershell
cd "C:\Users\Kavi.bharathi\Downloads\project-bolt-sb1-z6hmcgun (1)\project\promotion-engine"
docker-compose up -d
```

All services start automatically in the correct order.

View logs:
```powershell
docker-compose logs -f product-service
```

Check status:
```powershell
docker-compose ps
```

### Option 3: Use Quick Startup Script

Create a file `startup.bat` in the promotion-engine folder:

```batch
@echo off
echo Starting Promotion Engine Services...
echo.

REM Start MySQL
echo Step 1: Starting MySQL...
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0
timeout /t 3

REM Start Eureka
echo Step 2: Starting Eureka Server...
start cmd /k "cd eureka-server && mvn spring-boot:run"
timeout /t 10

REM Start other services
echo Step 3: Starting Microservices...
start cmd /k "cd product-service && mvn spring-boot:run"
timeout /t 3
start cmd /k "cd promotion-service && mvn spring-boot:run"
timeout /t 3
start cmd /k "cd order-service && mvn spring-boot:run"
timeout /t 3
start cmd /k "cd api-gateway && mvn spring-boot:run"

echo.
echo ✅ All services started!
echo Check Eureka Dashboard: http://localhost:8761
```

Run it:
```powershell
.\startup.bat
```

## ✅ Verification

1. Open browser and go to: http://localhost:8761/

2. You should see all services registered with status **UP**:
   - PRODUCT-SERVICE
   - PROMOTION-SERVICE
   - ORDER-SERVICE
   - API-GATEWAY

3. Test the API Gateway: http://localhost:8080/api/products

## 🚨 Important Notes

✅ **ALWAYS** start Eureka Server FIRST
✅ **ALWAYS** start MySQL BEFORE services
✅ Wait 5-10 seconds between starting each service
✅ Never start microservices before Eureka is fully started

## 📊 Service Ports

| Service | Port | Status |
|---------|------|--------|
| Eureka Server | 8761 | Must start FIRST |
| API Gateway | 8080 | Depends on Eureka |
| Product Service | 8081 | Depends on Eureka |
| Promotion Service | 8082 | Depends on Eureka |
| Order Service | 8084 | Depends on Eureka |
| MySQL | 3306 | Must be running |

## 🔍 Troubleshooting

### Still getting the error?
1. Verify Eureka is running: `curl http://localhost:8761/eureka/`
2. Check if port 8761 is in use: `netstat -an | find "8761"`
3. Stop all services and start fresh
4. Check firewall settings

### Services won't start?
1. Ensure MySQL is running: `docker ps | grep pe-mysql`
2. Check MySQL credentials in application.yml (username: root, password: root)
3. Verify no port conflicts
4. Check logs for specific errors

### Database errors?
1. Ensure MySQL is fully started (wait 10 seconds after docker run)
2. Try connecting manually: `mysql -h localhost -u root -proot`
3. Check if database directories exist and are writable

