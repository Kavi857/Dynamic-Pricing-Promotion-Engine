# 📋 COMPLETE SETUP & TROUBLESHOOTING GUIDE

## ✅ What I Fixed For You

### 1. Configuration Issues
- ✅ Fixed duplicate `spring` key in product-service YAML
- ✅ Corrected product-service port from 8083 → **8081**
- ✅ Added timeout configurations to all services:
  - `eureka-server-connect-timeout-seconds: 5`
  - `eureka-server-read-timeout-seconds: 8`
- ✅ Fixed order-service port to **8084** (to avoid conflicts)

### 2. Created Repositories
- ✅ PromotionRepository
- ✅ PromotionConditionRepository
- ✅ PromotionRewardRepository

### 3. Created Entities
- ✅ Promotion.java
- ✅ PromotionCondition.java
- ✅ PromotionReward.java

### 4. Created Startup Scripts
- ✅ START_ALL.bat (for Command Prompt)
- ✅ START_ALL.ps1 (for PowerShell)

---

## 🚀 HOW TO RUN NOW

### Method 1: ONE-CLICK STARTUP (EASIEST)

**Double-click this file:**
```
promotion-engine/START_ALL.bat
```

Done! Everything starts automatically.

### Method 2: PowerShell

```powershell
cd "C:\Users\Kavi.bharathi\Downloads\project-bolt-sb1-z6hmcgun (1)\project\promotion-engine"
.\START_ALL.ps1
```

### Method 3: Docker Compose

```bash
cd "C:\Users\Kavi.bharathi\Downloads\project-bolt-sb1-z6hmcgun (1)\project\promotion-engine"
docker-compose up -d
```

---

## ✅ VERIFY IT WORKS

After services start, open your browser:

### Eureka Dashboard
```
http://localhost:8761/
```

You should see:
```
Instances currently registered with Eureka

APPLICATION    RIBBON    INSTANCES
PRODUCT-SERVICE        UP (1) - 8081
PROMOTION-SERVICE      UP (1) - 8082
ORDER-SERVICE          UP (1) - 8084
API-GATEWAY            UP (1) - 8080
```

### Test API
```
curl http://localhost:8080/api/products
```

---

## 🔧 TROUBLESHOOTING

### Problem: Still Getting "Cannot execute request on any known server"

**Root Cause:** Eureka Server is not running

**Solution:**
```powershell
# Make sure MySQL is running FIRST
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0

# Wait 10 seconds

# Then start Eureka Server first in a new terminal
cd eureka-server
mvn clean spring-boot:run

# Wait for: "Tomcat started on port(s): 8761"

# ONLY THEN start other services
cd product-service
mvn clean spring-boot:run
```

### Problem: Service Still Shows Port 8083 in Logs

**Root Cause:** Old build is cached

**Solution:**
```powershell
# Clean all builds
Get-ChildItem -Recurse -Filter "target" -Directory | Remove-Item -Recurse -Force

# Run with clean build
mvn clean spring-boot:run
```

### Problem: "Connection refused" Error

**Root Cause:** MySQL is not running

**Solution:**
```powershell
# Check if MySQL container exists and is running
docker ps | findstr pe-mysql

# If not running, start it
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0

# If container exists but stopped, start it
docker start pe-mysql

# Wait 10 seconds for MySQL to fully initialize
```

### Problem: "Port already in use"

**Root Cause:** Previous services not fully stopped

**Solution:**
```powershell
# Kill all Java processes
Get-Process | Where-Object {$_.Name -match "java"} | Stop-Process -Force

# Or use Docker to stop everything
docker-compose down

# Wait 5 seconds and try again
```

### Problem: Service Started but Not Showing in Eureka Dashboard

**Root Cause:** Service couldn't connect to Eureka during registration

**Solution:**
1. Check Eureka logs - it should show registration messages
2. Check service logs for errors
3. Verify http://localhost:8761/eureka/ is accessible
4. Restart the service after Eureka is fully running

---

## 📊 SERVICE CONFIGURATION

### Port Mapping
| Service | Port | Database | Status |
|---------|------|----------|--------|
| Eureka Server | 8761 | N/A | Must start FIRST |
| API Gateway | 8080 | N/A | Depends on Eureka |
| Product Service | 8081 | product_db | Depends on Eureka |
| Promotion Service | 8082 | promotion_db | Depends on Eureka |
| Order Service | 8084 | order_db | Depends on Eureka |
| MySQL | 3306 | N/A | Must be running |

### Database Credentials
```
Host: localhost
Port: 3306
Username: root
Password: root
```

### Eureka Configuration
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    eureka-server-connect-timeout-seconds: 5
    eureka-server-read-timeout-seconds: 8
  instance:
    lease-renewal-interval-in-seconds: 30
    lease-expiration-duration-in-seconds: 90
```

---

## 🚨 IMPORTANT RULES

### ⚠️ Startup Order
1. **MySQL** (port 3306)
2. **Eureka Server** (port 8761) - MUST wait for it to fully start
3. **All Other Services** (wait 5-10 seconds between each)

### ⚠️ Waiting Times
- MySQL startup: 10 seconds
- Eureka Server startup: 15 seconds
- Between other services: 5-10 seconds

### ⚠️ Clean Builds
- After any configuration change: `mvn clean spring-boot:run`
- If seeing old port numbers in logs: `mvn clean spring-boot:run`
- If build problems persist: Delete all `target` folders and rebuild

---

## 📝 File Locations

### Configuration Files
```
promotion-engine/
├── eureka-server/src/main/resources/application.yml
├── product-service/src/main/resources/application.yml
├── promotion-service/src/main/resources/application.yml
├── order-service/src/main/resources/application.yml
├── api-gateway/src/main/resources/application.yml
```

### Repository Files
```
promotion-service/src/main/java/com/promotionengine/promotion/repository/
├── PromotionRepository.java
├── PromotionConditionRepository.java
└── PromotionRewardRepository.java
```

### Startup Scripts
```
promotion-engine/
├── START_ALL.bat
├── START_ALL.ps1
├── QUICK_START.md
└── FIX_EUREKA_ERROR.md
```

---

## 🎯 Next Steps After Startup

1. ✅ Verify all services are UP in Eureka Dashboard
2. ✅ Make a test API call to API Gateway
3. ✅ Check service logs for any warnings
4. ✅ Test each service endpoint individually
5. ✅ Monitor logs during operations

---

## 🆘 If All Else Fails

**Nuclear Option - Start Fresh:**

```powershell
# 1. Stop everything
docker-compose down
docker stop pe-mysql
docker rm pe-mysql

# 2. Clean builds
Get-ChildItem -Recurse -Filter "target" -Directory | Remove-Item -Recurse -Force

# 3. Start fresh
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0
timeout 10

# 4. Then use the startup script
.\START_ALL.ps1
```

---

## ✅ You're Ready!

Everything is now configured correctly. Use the startup scripts and follow the troubleshooting guide if you encounter any issues.

Good luck! 🚀

