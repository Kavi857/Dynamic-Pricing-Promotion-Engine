# Startup Guide - Promotion Engine Services

## ⚠️ IMPORTANT: Start Services in This Order

### Step 1: Start MySQL Database
```bash
# Using Docker (recommended)
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root --name pe-mysql mysql:8.0

# Verify MySQL is running
mysql -h localhost -u root -proot -e "SELECT 1"
```

### Step 2: Start Eureka Server (MUST BE FIRST)
```bash
cd promotion-engine/eureka-server
mvn spring-boot:run
```

**Wait for this message:**
```
Tomcat started on port(s): 8761 (http)
```

✅ Then access http://localhost:8761/ in your browser to verify it's running

### Step 3: Start Other Microservices (in any order, but wait 5-10 seconds between each)

**Terminal 1 - Product Service:**
```bash
cd promotion-engine/product-service
mvn spring-boot:run
# Expected port: 8081
```

**Terminal 2 - Promotion Service:**
```bash
cd promotion-engine/promotion-service
mvn spring-boot:run
# Expected port: 8082
```

**Terminal 3 - Order Service:**
```bash
cd promotion-engine/order-service
mvn spring-boot:run
# Expected port: 8084
```

**Terminal 4 - API Gateway:**
```bash
cd promotion-engine/api-gateway
mvn spring-boot:run
# Expected port: 8080
```

## ✅ Verification

Once all services are running, check the Eureka Dashboard:
- http://localhost:8761/

You should see:
- ✅ PRODUCT-SERVICE (port 8081)
- ✅ PROMOTION-SERVICE (port 8082)
- ✅ ORDER-SERVICE (port 8084)
- ✅ API-GATEWAY (port 8080)

All should show status: **UP**

## 🐳 Alternative: Using Docker Compose (Easiest)

```bash
cd promotion-engine
docker-compose up -d
```

This will automatically start all services in the correct order.

Check status:
```bash
docker-compose ps
```

View logs:
```bash
docker-compose logs -f eureka-server
docker-compose logs -f product-service
```

Stop all:
```bash
docker-compose down
```

## 🔧 Troubleshooting

### Services won't connect to Eureka:
- Verify Eureka Server is running on port 8761
- Check: `curl http://localhost:8761/eureka/`

### Services fail at startup:
- Make sure MySQL is running on port 3306
- Check database credentials: username `root`, password `root`
- Verify no port conflicts (8080, 8081, 8082, 8084, 8761, 3306)

### One service keeps restarting:
- Check logs for specific errors
- Ensure the database for that service exists (auto-created via `ddl-auto: update`)
- Check if Eureka is still running

## 📊 Architecture

```
┌─────────────────────────────────────────┐
│         Eureka Service Registry         │ :8761
│     (Discovery & Load Balancing)        │
└──────────────┬──────────────────────────┘
               │
    ┌──────────┼──────────┬──────────┐
    ▼          ▼          ▼          ▼
┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐
│Product │ │Promotion│ │ Order  │ │  API   │
│Service │ │Service  │ │Service │ │Gateway │
│:8081   │ │:8082    │ │:8084   │ │:8080   │
└────────┘ └────────┘ └────────┘ └────────┘
    │          │          │          │
    └──────────┴──────────┴──────────┘
              │
         MySQL Database
              :3306
```

## 🚀 Quick Start (One-Liner with Docker Compose)
```bash
cd promotion-engine && docker-compose up -d && docker-compose logs -f
```

