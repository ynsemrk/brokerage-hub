# Brokerage Spring Boot Application

## Overview
Java Spring Boot backend for a simplified brokerage system. Supports:
- Customers with JWT authentication
- Assets per customer (including TRY)
- BUY / SELL orders with PENDING / MATCHED / CANCELED status
- Reservation logic via usableSize
- Admin matching endpoint
- H2 in-memory database for easy local development
- Basic unit/integration tests

## Requirements
- Java 17+
- Maven 3.8+

## Build & Run

Build:
```bash
mvn clean package
```

Run:
```bash
java -jar target/brokerage-1.0.0.jar
```

Or during development:
```bash
mvn spring-boot:run
```

## Endpoints

### Authentication
- `POST /auth/register` - register customer  
  Body:
  ```json
  { "username": "emre", "password": "secret" }
  ```
- `POST /auth/login` - login, returns JWT  
  Body:
  ```json
  { "username": "emre", "password": "secret" }
  ```

Use header for customer requests:
```
Authorization: Bearer <token>
```

Admin uses Basic Auth with credentials from `application.properties` (default `admin:adminpass`).

### Assets
- `GET /assets` - list your assets
- `POST /assets?assetName=TRY&customerId=<id>&size=1000&usableSize=1000` - upsert asset (admin can override)

### Orders
- `POST /orders` - create order (BUY/SELL), body example:
  ```json
  {
    "assetName":"ABC",
    "orderSide":"BUY",
    "size":10,
    "price":5
  }
  ```
- `GET /orders` - list orders (can filter by customerId if admin)
- `DELETE /orders/{id}` - cancel pending order

### Admin Match
- `POST /admin/orders/{id}/match` - match a PENDING order

## Testing
Run:
```bash
mvn test
```

## Notes
- Replace JWT secret and admin password in production.
- H2 console: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:brokerage)
