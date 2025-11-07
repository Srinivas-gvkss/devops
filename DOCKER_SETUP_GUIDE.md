# Docker Containerization Setup Guide

This guide explains the Docker setup for the IT Support Ticketing System microservices.

## 📦 What Was Created

### Dockerfiles
All 7 microservices now have their own Dockerfile:
- ✅ `service-discovery/Dockerfile` (Port 8761)
- ✅ `api-gateway/Dockerfile` (Port 8082)
- ✅ `user-service/Dockerfile` (Port 8080)
- ✅ `ticket-service/Dockerfile` (Port 8083)
- ✅ `assignment-service/Dockerfile` (Port 8086) - **Port fixed from 8083**
- ✅ `notification-service/Dockerfile` (Port 8084)
- ✅ `reporting-service/Dockerfile` (Port 8085)

### .dockerignore Files
Each service has a `.dockerignore` file to exclude unnecessary files from Docker builds.

### Docker Compose
- ✅ `docker-compose.yml` - Orchestrates all services
- ✅ `init-databases.sql` - Automatically creates required databases

### Configuration Updates
- ✅ Fixed assignment-service port conflict (8083 → 8086)
- ✅ Updated all services to support environment variables for Docker networking
- ✅ Updated Eureka configurations to use service names in Docker environment

---

## 🚀 Quick Start

### Prerequisites
1. **Docker Desktop** installed and running
2. **Ports available**: 5432, 8761, 8080, 8082, 8083, 8084, 8085, 8086

### Step 1: Build and Start All Services

```bash
# From project root
docker-compose up --buildl
```

This will:
1. Build Docker images for all microservices
2. Start PostgreSQL container
3. Create required databases (user_db, ticket_db, assignment_db, reporting_db)
4. Start Service Discovery
5. Start all microservices in proper order

### Step 2: Run in Detached Mode (Background)

```bash
docker-compose up -d --build
```

### Step 3: View Logs

```bash
# View all logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f service-discovery
docker-compose logs -f api-gateway
docker-compose logs -f user-service
```

---

## 🔍 Verification

### Check Running Containers
```bash
docker-compose ps
```

### Check Service Health

1. **Eureka Dashboard**: http://localhost:8761
   - Should show all registered services

2. **API Gateway**: http://localhost:8082
   - Entry point for all API requests

3. **Test API Endpoint**:
```bash
curl http://localhost:8082/api/users
```

### Expected Services in Eureka
- ✅ USER-SERVICE (port 8080)
- ✅ TICKET-SERVICE (port 8083)
- ✅ ASSIGNMENT-SERVICE (port 8086)
- ✅ NOTIFICATION-SERVICE (port 8084)
- ✅ REPORTING-SERVICE (port 8085)
- ✅ API-GATEWAY (port 8082)

---

## 🛠️ Common Commands

### Start Services
```bash
docker-compose up              # Foreground
docker-compose up -d           # Background
docker-compose up --build      # Rebuild images
```

### Stop Services
```bash
docker-compose down            # Stop and remove containers
docker-compose down -v         # Stop and remove volumes (clean slate)
```

### Restart Specific Service
```bash
docker-compose restart user-service
```

### Rebuild Specific Service
```bash
docker-compose build user-service
docker-compose up -d user-service
```

### View Logs
```bash
docker-compose logs -f [service-name]
docker-compose logs --tail=100 [service-name]  # Last 100 lines
```

### Execute Commands in Container
```bash
# Access PostgreSQL
docker-compose exec postgres psql -U postgres

# Access service container shell
docker-compose exec user-service sh
```

### Clean Up
```bash
# Remove unused images
docker image prune -a

# Remove all containers, volumes, and images
docker-compose down -v --rmi all
```

---

## 📊 Service Ports

| Service | Port | Database |
|---------|------|----------|
| Service Discovery | 8761 | - |
| API Gateway | 8082 | - |
| User Service | 8080 | user_db |
| Ticket Service | 8083 | ticket_db |
| Assignment Service | 8086 | assignment_db |
| Notification Service | 8084 | - |
| Reporting Service | 8085 | reporting_db |
| PostgreSQL | 5432 | - |

---

## 🔧 Environment Variables

All services use environment variables for configuration in Docker:

### Database Configuration
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password

### Eureka Configuration
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` - Eureka server URL
- `EUREKA_INSTANCE_HOSTNAME` - Service hostname

### Default Values
All services fall back to localhost configurations if environment variables are not set, making them work both in Docker and local development.

---

## 🐛 Troubleshooting

### Port Conflicts
```bash
# Windows - Check if port is in use
netstat -ano | findstr :8082

# Linux/Mac - Check if port is in use
lsof -i :8082
```

### Build Failures
```bash
# Clean build without cache
docker-compose build --no-cache [service-name]
```

### Service Not Registering with Eureka
1. Check service logs: `docker-compose logs [service-name]`
2. Verify Eureka is running: http://localhost:8761
3. Check Eureka URL in service configuration

### Database Connection Issues
1. Verify PostgreSQL is healthy: `docker-compose ps`
2. Check databases exist:
```bash
docker-compose exec postgres psql -U postgres -l
```
3. Check service database configuration in logs

### Network Issues
```bash
# Inspect Docker network
docker network ls
docker network inspect ticket-backend_ticketing-network
```

### Reset Everything
```bash
# Stop everything and remove all data
docker-compose down -v --rmi all

# Rebuild from scratch
docker-compose up --build
```

---

## 📝 Notes

1. **First Run**: Database initialization script runs automatically on first PostgreSQL startup
2. **Startup Order**: Services start with proper dependencies:
   - PostgreSQL → Service Discovery → Other Services → API Gateway
3. **Health Checks**: PostgreSQL has health checks to ensure services wait for it
4. **Networking**: All services are on the same Docker network (`ticketing-network`)
5. **Data Persistence**: PostgreSQL data is stored in a Docker volume (`pgdata`)

---

## 🔄 Development Workflow

### Local Development (Without Docker)
Services can still run locally using the same configurations - environment variables default to localhost values.

### Docker Development
1. Make code changes
2. Rebuild service: `docker-compose build [service-name]`
3. Restart service: `docker-compose restart [service-name]`

### Production Considerations
- Use environment-specific configuration files
- Set up proper secrets management
- Configure resource limits
- Set up monitoring and logging
- Consider Kubernetes for orchestration

---

**Created**: 2024  
**Docker Compose Version**: 3.9  
**Java Version**: 17 (Eclipse Temurin)  
**PostgreSQL Version**: 15

