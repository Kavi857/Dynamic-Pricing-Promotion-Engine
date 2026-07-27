# ⚡ QUICK START - 30 Seconds to Success

## 🚀 Fastest Way to Start Everything

### Option 1: Use Automated Script (RECOMMENDED)

**Using Batch File (Windows CMD):**
```bash
Double-click: START_ALL.bat
```

**Using PowerShell:**
```powershell
# Open PowerShell and run:
.\START_ALL.ps1
```

**That's it!** The script will:
1. ✅ Start MySQL
2. ✅ Start Eureka Server
3. ✅ Start all 4 microservices automatically
4. ✅ Open the Eureka Dashboard in your browser

### Option 2: Manual Startup (If Script Doesn't Work)

**Terminal 1 - Eureka Server (MUST START FIRST):**
```powershell
cd eureka-server
mvn clean spring-boot:run
```
Wait for: `Tomcat started on port(s): 8761`

**Terminal 2 - Product Service:**
```powershell
cd product-service
mvn clean spring-boot:run
```

**Terminal 3 - Promotion Service:**
```powershell
cd promotion-service
mvn clean spring-boot:run
```

**Terminal 4 - Order Service:**
```powershell
cd order-service
mvn clean spring-boot:run
```

**Terminal 5 - API Gateway:**
```powershell
cd api-gateway
mvn clean spring-boot:run
```

### Option 3: Docker Compose (Easiest for Production)

```powershell
docker-compose up -d
```

## ✅ How to Verify Everything Works

1. Open browser: **http://localhost:8761/**

2. You should see Eureka Dashboard with all services **UP**:
   ```
   ✅ PRODUCT-SERVICE (8081)
   ✅ PROMOTION-SERVICE (8082)
   ✅ ORDER-SERVICE (8084)
   ✅ API-GATEWAY (8080)
   ```

3. Test API Gateway:
   ```
   curl http://localhost:8080/api/products
   ```

## 🛑 If Services Still Fail to Start

### Clear Build Cache:
```powershell
# Run this in promotion-engine folder:
Get-ChildItem -Recurse -Filter "target" -Directory | Remove-Item -Recurse -Force
```

### Verify Eureka is Running:
```powershell
curl http://localhost:8761/eureka/
```

### Check MySQL is Running:
```powershell
docker ps | findstr pe-mysql
```

### Kill Process on Port (if needed):
```powershell
# For Eureka (8761)
Get-Process | Where-Object {$_.Name -match "java"} | Stop-Process -Force

# Or find specific port
netstat -ano | findstr :8761
taskkill /PID <PID> /F
```

## 📊 Service Ports

| Service | Port | URL |
|---------|------|-----|
| Eureka Server | 8761 | http://localhost:8761 |
| API Gateway | 8080 | http://localhost:8080 |
| Product Service | 8081 | http://localhost:8081 |
| Promotion Service | 8082 | http://localhost:8082 |
| Order Service | 8084 | http://localhost:8084 |
| MySQL | 3306 | localhost:3306 |

## ⚠️ GOLDEN RULES

1. ✅ **Eureka MUST start first** - before any microservices
2. ✅ **Wait 5-10 seconds** between starting each service
3. ✅ **MySQL must be running** on port 3306
4. ✅ **Clean builds** if you see old port numbers (use `mvn clean`)

## 🔍 Troubleshooting

### Error: "Cannot execute request on any known server"
- Eureka is not running
- Solution: Start Eureka Server FIRST

### Error: "Connection refused"
- MySQL is not running
- Solution: `docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0`

### Error: "Port already in use"
- Another process is using the port
- Solution: Kill the process or use `docker-compose down`

### Service won't start after I made changes
- Old build is cached
- Solution: Run `mvn clean spring-boot:run`

## 🎯 Next Steps

After services are running:

1. **View Eureka Dashboard**: http://localhost:8761/
2. **Test Services**: http://localhost:8080/api/products
3. **Check Logs**: Look at each service's terminal window
4. **Make API Calls**: Use Postman or curl

Enjoy! 🎉

