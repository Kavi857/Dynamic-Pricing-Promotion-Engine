# Dynamic Pricing & Promotion Engine

An enterprise-grade microservices application demonstrating a **Generic Rule Engine** for automatic promotion evaluation and offer application.

## Architecture

```
Frontend (HTML/CSS/JS)
        |
   API Gateway (Spring Cloud Gateway)  :8080
        |
   Eureka Server (Service Discovery)   :8761
        |
   +----------------+----------------+----------------+
   |                |                |
Product Service  Promotion Service  Order Service
   :8081           :8082             :8083
   product_db      promotion_db      order_db
```

## Microservices

| Service | Port | Database | Responsibility |
|---------|------|----------|----------------|
| Eureka Server | 8761 | - | Service discovery |
| API Gateway | 8080 | - | Routing, CORS, single entry point |
| Product Service | 8081 | product_db | Static products & categories |
| Promotion Service | 8082 | promotion_db | Rule engine, admin CRUD, auth |
| Order Service | 8083 | order_db | Cart, checkout, order history |

## Technology Stack

- Java 17, Spring Boot 3.x, Spring Cloud 2023.0.1
- Spring Cloud Gateway, Eureka, OpenFeign
- Spring Data JPA, Hibernate, MySQL 8
- Spring Security (admin authentication)
- Maven multi-module
- HTML5, CSS3, Vanilla JavaScript (ES6), Fetch API

## Promotion Engine Workflow

1. Customer adds products to cart
2. On checkout, Order Service fetches product details from Product Service (OpenFeign)
3. Order Service sends cart to Promotion Service for evaluation
4. Promotion Service loads all active promotions
5. Validates date ranges and usage limits
6. Evaluates every configured condition (generic rule engine)
7. Identifies matched promotions and calculates discounts/cashback
8. Resolves priority and stackable rules
9. Selects the best promotion automatically
10. Order Service calculates final payable and saves the order
11. Frontend displays the complete pricing summary

## Generic Rule Engine

Conditions are fully configurable (no hardcoded rules):

| Field | Operators | Example Value |
|-------|-----------|---------------|
| cartTotal | >, >=, <, <=, ==, != | 50 |
| itemCount | >, >=, <, <=, == | 3 |
| category | contains, not_contains | Electronics |
| productName | contains, in | Pizza |
| couponCode | contains | SAVE20 |
| minQuantity | >, >= | 2 |

Reward types: `PERCENTAGE_DISCOUNT`, `FLAT_DISCOUNT`, `CASHBACK`, `FREE_DELIVERY`

## Running the Application

### Prerequisites
- Java 17
- Maven
- MySQL 8

### Option 1: Docker Compose (recommended)

```bash
docker-compose up --build
```

Then open the frontend:
```bash
cd frontend
python3 -m http.server 5500
```
Visit http://localhost:5500

### Option 2: Manual

1. Start MySQL on localhost:3306 (user: root, password: root)
2. Start Eureka Server: `cd eureka-server && mvn spring-boot:run`
3. Start API Gateway: `cd api-gateway && mvn spring-boot:run`
4. Start Product Service: `cd product-service && mvn spring-boot:run`
5. Start Promotion Service: `cd promotion-service && mvn spring-boot:run`
6. Start Order Service: `cd order-service && mvn spring-boot:run`
7. Serve the frontend folder on any static server

## Admin Access

- URL: http://localhost:5500 (click Admin in nav)
- Username: `admin`
- Password: `admin123`

## Seeded Data

### Products
- **Food**: Pizza, Burger, Coffee, Pasta
- **Electronics**: Laptop, Keyboard, Mouse, Smart Watch
- **Clothing**: Shoes, Jacket, T-Shirt

### Promotions
1. 10% off on orders above $50 (AUTO, max $20)
2. Flat $15 off Electronics (AUTO)
3. SAVE20 - $20 off over $100 (COUPON)
4. 5% Cashback on Food (AUTO, stackable)
5. Holiday Season 25% off over $200 (SEASONAL, max $100)

## API Endpoints (via Gateway :8080)

### Products
- `GET /api/products` - all products
- `GET /api/products?categoryId={id}` - filter by category
- `GET /api/products/{id}` - product details
- `GET /api/categories` - all categories

### Promotions
- `POST /api/promotions/evaluate` - evaluate cart against promotions

### Admin
- `POST /api/admin/login` - admin login
- `GET /api/admin/promotions` - list all promotions
- `POST /api/admin/promotions` - create promotion
- `PUT /api/admin/promotions/{id}` - update promotion
- `DELETE /api/admin/promotions/{id}` - delete promotion
- `PUT /api/admin/promotions/{id}/toggle?enabled={bool}` - enable/disable
- `GET /api/admin/stats` - dashboard statistics

### Orders
- `POST /api/orders/checkout` - checkout with promotion evaluation
- `GET /api/orders` - order history
- `GET /api/orders/{id}` - order details
