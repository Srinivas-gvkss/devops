# IT Support Ticketing System - Microservices Setup

## Overview

This document explains the proper microservices architecture implementation for the IT Support Ticketing System, including service discovery, API Gateway routing, and database migrations.

## Architecture Diagram

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │  API Gateway    │    │ Service         │
│   (React)       │───▶│   (Port 8082)   │───▶│ Discovery       │
│   Port 5173     │    │                 │    │ (Eureka)        │
└─────────────────┘    └─────────────────┘    │ Port 8761       │
                                               └─────────────────┘
                                                        │
                                               ┌────────▼────────┐
                                               │   User Service  │
                                               │   Port 8080     │
                                               └─────────────────┘
```

## Service Communication Flow

1. **Frontend** → **API Gateway** (Port 8082)
2. **API Gateway** → **Service Discovery** (Eureka - Port 8761)
3. **API Gateway** → **User Service** (Port 8080)

## Configuration Changes Made

### 1. Frontend Configuration (api.js)

**Before:**
```javascript
return 'http://localhost:8080'; // Direct to User Service
```

**After:**
```javascript
return 'http://localhost:8082'; // Through API Gateway
```

### 2. API Gateway Configuration (application.yml)

**Before:**
```yaml
filters:
  - StripPrefix=2  # Incorrect - would strip /api prefix
```

**After:**
```yaml
filters:
  - RewritePath=/api/(?<segment>.*), /api/$\{segment}  # Correct - preserves /api prefix
```

### 3. Data Initialization

**Before:** Java-based data initialization in `DataInitializer.java`
**After:** Database migrations using Flyway

## Database Migrations

### Migration Files Created:
- `V1__Create_initial_tables.sql` - Creates all database tables and indexes
- `V2__Insert_default_roles.sql` - Inserts default system roles
- `V3__Insert_default_departments.sql` - Inserts default departments

### Flyway Configuration Added:
```properties
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
spring.flyway.validate-on-migrate=true
spring.flyway.clean-disabled=true
```

## Service Startup Order

### 1. Start Service Discovery (Eureka Server)
```bash
cd ticketing-backend/service-discovery
mvn spring-boot:run
```
- **Port:** 8761
- **URL:** http://localhost:8761
- **Purpose:** Service registry and discovery

### 2. Start User Service
```bash
cd ticketing-backend/user-service
mvn spring-boot:run
```
- **Port:** 8080
- **Registers with:** Eureka Server
- **Database:** Runs migrations automatically on startup

### 3. Start API Gateway
```bash
cd ticketing-backend/api-gateway
mvn spring-boot:run
```
- **Port:** 8082
- **Registers with:** Eureka Server
- **Routes:** All API requests to appropriate services

### 4. Start Frontend
```bash
cd ticketing-frontend
npm run dev
```
- **Port:** 5173 (Vite dev server)
- **API Base URL:** http://localhost:8082 (API Gateway)

## API Routing

### User Service Routes (through API Gateway)
- `POST /api/auth/login` → User Service
- `POST /api/auth/signup` → User Service
- `GET /api/users/**` → User Service
- `GET /api/departments/**` → User Service
- `GET /api/roles/**` → User Service

### Future Service Routes
- `GET /api/tickets/**` → Ticket Service
- `GET /api/assignments/**` → Assignment Service
- `GET /api/notifications/**` → Notification Service
- `GET /api/reports/**` → Reporting Service

## Verification Steps

### 1. Check Service Discovery
Visit http://localhost:8761 to see registered services:
- ✅ API-GATEWAY
- ✅ USER-SERVICE

### 2. Test API Gateway Routing
```bash
# Test signup through API Gateway
curl -X POST http://localhost:8082/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "username": "testuser",
    "password": "Test@123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### 3. Test Frontend Connection
- Open http://localhost:5173
- Try to sign up a new user
- Check browser network tab - requests should go to port 8082

## Benefits of This Setup

1. **Centralized Routing:** All API requests go through API Gateway
2. **Service Discovery:** Automatic service registration and discovery
3. **Load Balancing:** API Gateway provides load balancing capabilities
4. **Scalability:** Easy to add new services and scale existing ones
5. **Database Migrations:** Version-controlled database schema changes
6. **Environment Separation:** Clear separation between development, staging, and production

## Troubleshooting

### Common Issues:

1. **Service Not Registered in Eureka**
   - Check if Eureka Server is running on port 8761
   - Verify service configuration in application.yml

2. **API Gateway Not Routing**
   - Check API Gateway logs for routing errors
   - Verify service names match between gateway and services

3. **Database Migration Failures**
   - Check PostgreSQL connection
   - Verify migration files are in correct location
   - Check Flyway configuration

4. **Frontend Connection Issues**
   - Verify API Gateway is running on port 8082
   - Check browser network tab for request URLs
   - Verify CORS configuration in API Gateway

## Next Steps

1. **Complete Other Services:** Implement Ticket Service, Assignment Service, etc.
2. **Add Monitoring:** Implement logging and monitoring across services
3. **Security:** Add rate limiting and additional security measures
4. **Testing:** Add comprehensive integration tests
5. **Deployment:** Prepare for production deployment with Docker/Kubernetes
