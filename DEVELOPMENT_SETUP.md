# IT Support Ticketing System - Development Setup

## Overview
This document provides setup instructions for the IT Support Ticketing System development environment.

## Prerequisites
- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6 or higher
- Node.js 16 or higher (for frontend)

## Environment Variables Setup

For security and following industry best practices, all sensitive configuration is externalized through environment variables.

### Required Environment Variables

Create a `.env` file in your development environment or set these variables:

```bash
# Database Configuration
DATABASE_URL=jdbc:postgresql://localhost:5432/ticketing_db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=your_db_password

# JWT Configuration
JWT_SECRET=your_jwt_secret_key_here
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000

# Email Configuration (for development - use MailHog or similar)
MAIL_HOST=localhost
MAIL_PORT=1025
MAIL_USERNAME=dev@localhost
MAIL_PASSWORD=dev
MAIL_SMTP_AUTH=false
MAIL_SMTP_STARTTLS=false

# Spring Profile
SPRING_PROFILES_ACTIVE=default
```

### Setting Up Development Database

1. Install PostgreSQL and create the database:
```sql
CREATE DATABASE ticketing_db;
CREATE USER postgres WITH PASSWORD 'your_db_password';
GRANT ALL PRIVILEGES ON DATABASE ticketing_db TO postgres;
```

2. The application will automatically run database migrations on startup.

## Initial System Setup

### 1. Start the Services

Start services in this order:

1. **Service Discovery** (port 8761):
```bash
cd service-discovery
mvn spring-boot:run
```

2. **User Service** (port 8080):
```bash
cd user-service
mvn spring-boot:run
```

3. **API Gateway** (port 8082):
```bash
cd api-gateway
mvn spring-boot:run
```

4. **Other Services** (ticket-service, etc.):
```bash
cd ticket-service
mvn spring-boot:run
```

### 2. Initialize System Administrator

After all services are running, create the initial system administrator:

```bash
curl -X POST http://localhost:8082/api/auth/init-admin \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@yourcompany.com",
    "username": "admin",
    "password": "YourSecurePassword123!",
    "firstName": "System",
    "lastName": "Administrator",
    "phoneNumber": "+1-000-000-0000"
  }'
```

**Note**: This endpoint only works if no admin user exists. After the first admin is created, this endpoint will return a 409 error.

### 3. Start Frontend

```bash
cd ../ticketing-frontend
npm install
npm run dev
```

The frontend will be available at: http://localhost:5173

## Login Credentials

Use the admin credentials you created in step 2 above to log in to the system.

## Security Notes

- All sensitive data is externalized through environment variables
- No hardcoded passwords or secrets in the codebase
- Debug endpoints have been removed from production code
- JWT secrets should be at least 256 bits (32+ characters)
- Database passwords should be strong and unique

## API Documentation

Once the services are running, you can access:

- User Service API Docs: http://localhost:8080/api/swagger-ui.html
- API Gateway routes all requests through: http://localhost:8082

## Development Tools

### MailHog (for email testing)
Install MailHog for email testing in development:
```bash
# On macOS
brew install mailhog
mailhog

# Or download from: https://github.com/mailhog/MailHog/releases
```

MailHog web interface: http://localhost:8025

### Database Management
Use your preferred PostgreSQL client:
- pgAdmin
- DBeaver
- DataGrip
- psql command line

## Troubleshooting

### Service Discovery Issues
Make sure Eureka server is running first before starting other services.

### Database Connection Issues
1. Verify PostgreSQL is running
2. Check database credentials in environment variables
3. Ensure database exists and user has proper permissions

### JWT Token Issues
1. Verify JWT_SECRET is set and sufficiently long
2. Check token expiration settings
3. Clear browser localStorage if needed

### CORS Issues
CORS is handled by the API Gateway. All frontend requests should go through:
`http://localhost:8082/api/*`

## Production Deployment

For production deployment:
1. Use strong, unique passwords and secrets
2. Set up proper SSL/TLS certificates
3. Configure production database with connection pooling
4. Set up proper logging and monitoring
5. Use environment-specific configuration
6. Implement proper backup strategies

## Support

For development issues, check:
1. Service logs in the console
2. Database connectivity
3. Environment variable configuration
4. Port conflicts

All services have health check endpoints at `/actuator/health` for monitoring.
