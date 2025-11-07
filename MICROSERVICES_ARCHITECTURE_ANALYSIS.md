# IT Support Ticketing System - Comprehensive Microservices Architecture Analysis

## 📋 Executive Summary

This document provides a comprehensive analysis of the IT Support Ticketing System microservices backend built with Spring Boot. The system follows a distributed microservices architecture pattern with service discovery, API Gateway routing, and independent service databases.

---

## 🏗️ Architecture Overview

### System Architecture Pattern
- **Pattern**: Microservices Architecture with Service Mesh
- **Service Discovery**: Netflix Eureka Server
- **API Gateway**: Spring Cloud Gateway (Reactive)
- **Communication**: Synchronous REST APIs through Gateway
- **Database Strategy**: Database-per-Service pattern

### Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 17 | Programming Language |
| **Spring Boot** | 3.2.5 | Application Framework |
| **Spring Cloud** | 2023.0.0 | Microservices Framework |
| **Netflix Eureka** | Latest | Service Discovery |
| **Spring Cloud Gateway** | Latest | API Gateway |
| **PostgreSQL** | Latest | Primary Database |
| **Flyway** | 10.8.1 | Database Migration |
| **JWT** | 0.11.5 | Authentication |
| **Spring Security** | Latest | Security Framework |
| **SpringDoc OpenAPI** | 2.0.2 | API Documentation |
| **Lombok** | Latest | Code Generation |
| **Maven** | 3.x | Build Tool |

---

## 🔧 Microservices Breakdown

### 1. **Service Discovery (Eureka Server)**
**Port**: `8761`  
**Service Name**: `service-discovery`

#### Purpose
- Central service registry for all microservices
- Enables service-to-service discovery
- Health monitoring of registered services

#### Key Components
- **Main Class**: `ServiceDiscoveryApplication` with `@EnableEurekaServer`
- **Configuration**: Standalone Eureka server (doesn't register itself)

#### Features
- Service registration and discovery
- Health check monitoring
- Load balancing support

---

### 2. **API Gateway**
**Port**: `8082`  
**Service Name**: `api-gateway`

#### Purpose
- Single entry point for all client requests
- Route requests to appropriate microservices
- Load balancing across service instances
- CORS handling
- Request/Response transformation

#### Routing Configuration

| Route ID | Service | Path Patterns | Load Balancer URI |
|----------|---------|--------------|-------------------|
| `user-service` | User Service | `/api/users/**`, `/api/auth/**`, `/api/departments/**`, `/api/roles/**`, `/api/teams/**` | `lb://USER-SERVICE` |
| `ticket-service` | Ticket Service | `/api/tickets/**` | `lb://TICKET-SERVICE` |
| `assignment-service` | Assignment Service | `/api/assignments/**` | `lb://ASSIGNMENT-SERVICE` |
| `notification-service` | Notification Service | `/api/notifications/**` | `lb://NOTIFICATION-SERVICE` |
| `reporting-service` | Reporting Service | `/api/reports/**` | `lb://REPORTING-SERVICE` |

#### Key Features
- **Load Balancing**: Uses `lb://` protocol for service discovery-based load balancing
- **Path Rewriting**: Preserves `/api` prefix in downstream services
- **Eureka Integration**: Fetches service registry for routing
- **Logging**: Debug-level logging for gateway operations

---

### 3. **User Service**
**Port**: `8080`  
**Service Name**: `USER-SERVICE`  
**Database**: `postgres` (default) or configurable  
**Context Path**: `/api`

#### Purpose
- User management and authentication
- Role-based access control (RBAC)
- Department and team management
- JWT token generation and validation

#### Key Components

##### **Controllers**
1. **AuthController** (`/api/auth`)
   - `POST /login` - User authentication
   - `POST /signup` - User registration
   - `POST /init-admin` - Initialize system administrator
   - `POST /refresh-token` - Refresh JWT tokens
   - `POST /forgot-password` - Password reset request
   - `POST /reset-password` - Password reset confirmation
   - `POST /change-password` - Change password (authenticated)

2. **UserController** (`/api/users`)
   - `GET /` - Get all users (paginated)
   - `GET /{id}` - Get user by ID
   - `POST /` - Create user (admin)
   - `PUT /{id}` - Update user
   - `DELETE /{id}` - Delete user
   - `GET /profile` - Get current user profile
   - `PUT /profile` - Update current user profile
   - `GET /search` - Search users
   - `PUT /{id}/status` - Update user status
   - `PUT /{id}/roles` - Update user roles

3. **DepartmentController** (`/api/departments`)
   - `GET /` - Get all departments
   - `GET /{id}` - Get department by ID
   - `POST /` - Create department
   - `PUT /{id}` - Update department
   - `DELETE /{id}` - Delete department

4. **RoleController** (`/api/roles`)
   - `GET /` - Get all roles
   - `GET /{id}` - Get role by ID
   - `POST /` - Create role
   - `PUT /{id}` - Update role
   - `DELETE /{id}` - Delete role

5. **TeamController** (`/api/teams`)
   - `GET /` - Get all teams
   - `GET /{id}` - Get team by ID
   - `POST /` - Create team
   - `PUT /{id}` - Update team
   - `DELETE /{id}` - Delete team
   - `POST /{id}/members` - Add team members
   - `DELETE /{id}/members/{userId}` - Remove team member

##### **Entities**
1. **User**
   - Primary entity for user management
   - Relationships: Department (ManyToOne), UserRoles (OneToMany)
   - Security fields: password (Argon2 hashed), account status, lockout tracking

2. **Role**
   - System roles (SYSTEM_ADMIN, DEPARTMENT_HEAD, TEAM_LEAD, SUPPORT_AGENT, END_USER)

3. **UserRole**
   - Many-to-many relationship between User and Role
   - Supports primary role designation

4. **Department**
   - Organizational departments (IT, HR, Finance, etc.)

5. **Team**
   - Support teams within departments

6. **TeamMember**
   - Many-to-many relationship between User and Team

##### **Security Features**
- **Password Encoding**: Argon2 (stronger than BCrypt)
- **JWT Authentication**: Access tokens and refresh tokens
- **Account Lockout**: Automatic lockout after failed login attempts
- **Role-Based Access Control**: Method-level security with `@PreAuthorize`
- **Password Reset**: Email-based password reset flow

##### **Database Migrations**
- Flyway migrations in `src/main/resources/db/migration/`
- Versioned schema changes
- Automatic migration on startup

##### **Configuration**
- Connection pooling (HikariCP)
- Response compression
- Caching for departments and roles
- Email integration for notifications

---

### 4. **Ticket Service**
**Port**: `8083`  
**Service Name**: `TICKET-SERVICE`  
**Database**: `ticket_db` (configurable)

#### Purpose
- Ticket creation and management
- Ticket lifecycle management (status, priority, assignment)
- Comment/note system
- Ticket statistics and reporting

#### Key Components

##### **Controllers**
1. **TicketController** (`/api/tickets`)
   
   **Ticket Management**:
   - `POST /` - Create new ticket
   - `GET /{id}` - Get ticket by ID
   - `PUT /{id}` - Update ticket
   - `DELETE /{id}` - Delete ticket (admin)
   - `GET /` - Get all tickets (staff, paginated)
   - `GET /my-tickets` - Get current user's tickets
   - `GET /user/{userId}` - Get tickets by user (staff)
   - `POST /{id}/escalate` - Escalate ticket priority

   **Statistics**:
   - `GET /stats/my-stats` - Get current user's ticket statistics
   - `GET /stats/user/{userId}` - Get user ticket statistics (staff)

   **Categories**:
   - `GET /categories` - Get available ticket categories

   **Comments**:
   - `POST /{id}/comments` - Add comment to ticket
   - `GET /{id}/comments` - Get ticket comments
   - `PUT /comments/{commentId}` - Update comment
   - `DELETE /comments/{commentId}` - Delete comment (admin)
   - `GET /{id}/comments/count` - Get comment count

##### **Entities**
1. **Ticket**
   - Core ticket entity
   - Fields: title, description, category, subcategory, priority, status
   - Relationships: createdBy (user ID), assignedTo (user ID)
   - Timestamps: createdAt, updatedAt, resolvedAt

2. **Comment**
   - Ticket comments and internal notes
   - Fields: content, isInternal (staff-only notes)
   - Relationships: ticket (ManyToOne), createdBy (user ID)

##### **Enums**
- **TicketStatus**: OPEN, IN_PROGRESS, RESOLVED, CLOSED, CANCELLED
- **TicketPriority**: LOW, MEDIUM, HIGH, URGENT
- **TicketCategory**: HARDWARE, SOFTWARE, NETWORK, EMAIL, ACCOUNT, OTHER
- **TicketSubcategory**: Various subcategories per category

##### **Business Logic**
- Auto-ticket number generation (TKT prefix)
- Access control (users see own tickets, staff see all)
- Status transition validation
- Escalation workflow
- Comment visibility (public vs internal notes)

##### **Security**
- JWT-based authentication
- Role-based access control
- User can only modify their own tickets (unless staff)

---

### 5. **Assignment Service**
**Port**: `8083` (Note: Port conflict with ticket-service!)  
**Service Name**: `ASSIGNMENT-SERVICE`  
**Database**: `assignment_db`

#### Purpose
- Ticket assignment logic
- Workload balancing
- Assignment rules and policies

#### Current Status
- **Configuration Issue**: Port 8083 conflicts with ticket-service
- **Recommendation**: Change to port 8086
- Minimal implementation (needs development)

---

### 6. **Notification Service**
**Port**: `8084`  
**Service Name**: `NOTIFICATION-SERVICE`

#### Purpose
- Email notifications
- SMS notifications (future)
- Push notifications (future)
- Notification preferences

#### Key Features
- Email service integration (SMTP)
- Configurable mail server (Gmail SMTP in config)
- Notification templates (to be implemented)

#### Current Status
- Basic service structure
- Email configuration ready
- Requires controller and service implementation

---

### 7. **Reporting Service**
**Port**: `8085`  
**Service Name**: `REPORTING-SERVICE`  
**Database**: `reporting_db`

#### Purpose
- Ticket analytics and reporting
- Performance metrics
- Dashboard data aggregation
- Export functionality (future)

#### Current Status
- Basic service structure
- Database configured
- Requires implementation of reporting logic

---

## 🔄 Service Communication Flow

### Request Flow
```
Client (Frontend)
    ↓
API Gateway (Port 8082)
    ↓
Eureka Server (Port 8761) - Service Discovery
    ↓
Target Microservice (via Load Balancer)
    ↓
Response back through Gateway
```

### Example: User Login Flow
1. Frontend → `POST http://localhost:8082/api/auth/login`
2. API Gateway matches route to `USER-SERVICE`
3. Gateway queries Eureka for `USER-SERVICE` instances
4. Gateway forwards request to User Service instance (Load balanced)
5. User Service processes authentication
6. Response flows back: User Service → Gateway → Frontend

### Inter-Service Communication
- **Pattern**: Synchronous REST calls
- **Discovery**: Through Eureka service registry
- **Authentication**: JWT tokens passed between services
- **Load Balancing**: Client-side load balancing via Gateway

---

## 🗄️ Database Architecture

### Database-per-Service Pattern

| Service | Database | Purpose |
|---------|----------|---------|
| User Service | `postgres` (default) or configurable | Users, roles, departments, teams |
| Ticket Service | `ticket_db` | Tickets, comments |
| Assignment Service | `assignment_db` | Assignments, workload data |
| Reporting Service | `reporting_db` | Analytics, reports |

### Key Database Features

#### User Service Database
- **Migration Tool**: Flyway
- **Tables**: users, roles, user_roles, departments, teams, team_members
- **Indexes**: Email, username, status for performance
- **Audit Fields**: created_at, updated_at, created_by, updated_by

#### Ticket Service Database
- **Migration Tool**: Flyway
- **Tables**: tickets, comments
- **Relationships**: User IDs (references user service, not foreign keys)

---

## 🔐 Security Architecture

### Authentication Flow
1. User submits credentials via `/api/auth/login`
2. User Service validates credentials
3. User Service generates JWT access token + refresh token
4. Tokens returned to client
5. Client includes access token in `Authorization: Bearer <token>` header
6. Gateway/Services validate token on each request

### JWT Configuration
- **Secret**: Configurable via `JWT_SECRET` environment variable
- **Access Token Expiration**: 15 minutes (900,000 ms) default
- **Refresh Token Expiration**: 7 days (604,800,000 ms) default
- **Algorithm**: HS512 (HMAC with SHA-512)

### Security Features
- **Password Hashing**: Argon2 (resistant to GPU attacks)
- **Account Lockout**: After 3 failed login attempts
- **Token Validation**: JWT signature and expiration checks
- **Role-Based Access**: Method-level `@PreAuthorize` annotations
- **CORS**: Handled at Gateway level

---

## 📊 Service Ports Summary

| Service | Port | Status | Notes |
|---------|------|---------|-------|
| Service Discovery | 8761 | ✅ Active | Eureka Server |
| API Gateway | 8082 | ✅ Active | Entry point |
| User Service | 8080 | ✅ Active | Fully implemented |
| Ticket Service | 8083 | ✅ Active | Fully implemented |
| Assignment Service | 8083 | ⚠️ Conflict | Port conflict! Should be 8086 |
| Notification Service | 8084 | 🟡 Partial | Structure ready, needs implementation |
| Reporting Service | 8085 | 🟡 Partial | Structure ready, needs implementation |

**⚠️ CRITICAL ISSUE**: Assignment Service has port conflict with Ticket Service (both use 8083)

---

## 🛠️ Configuration Management

### Environment Variables
All sensitive configuration externalized:

```bash
# Database
DATABASE_URL=jdbc:postgresql://localhost:5432/dbname
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=password

# JWT
JWT_SECRET=your-secret-key
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000

# Email
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# Spring Profile
SPRING_PROFILES_ACTIVE=default
```

### Configuration Files
- **Parent POM**: Centralized dependency management
- **Service-specific**: `application.yml` or `application.properties`
- **Profile-based**: Support for multiple environments

---

## 📦 Dependency Management

### Parent POM Structure
- **Parent**: `ticketing-system` (pom packaging)
- **Modules**: All 7 services as Maven modules
- **Version Management**: Centralized in parent POM
- **Build Tool**: Maven with Spring Boot plugin

### Key Dependencies (Managed)
- Spring Boot 3.2.5
- Spring Cloud 2023.0.0
- PostgreSQL 42.7.1
- JWT 0.11.5
- SpringDoc OpenAPI 2.0.2

---

## 🚀 Deployment Architecture

### Service Startup Order
1. **Service Discovery** (Eureka Server) - Port 8761
2. **User Service** - Port 8080 (registers with Eureka)
3. **Ticket Service** - Port 8083 (registers with Eureka)
4. **Other Services** - Register as they start
5. **API Gateway** - Port 8082 (registers with Eureka, starts routing)

### Health Checks
- All services expose `/actuator/health` endpoint
- Eureka monitors service health
- Unhealthy services automatically removed from registry

---

## 📝 API Documentation

### Swagger/OpenAPI
- **User Service**: http://localhost:8080/api/swagger-ui.html
- **Ticket Service**: http://localhost:8083/swagger-ui.html
- **API Gateway**: Routes to service-specific docs

### Documentation Features
- OpenAPI 3.0 specification
- Interactive API testing
- Request/response schemas
- Authentication integration

---

## 🔍 Code Quality & Patterns

### Design Patterns Used
1. **Repository Pattern**: Data access abstraction
2. **Service Layer Pattern**: Business logic separation
3. **DTO Pattern**: Data transfer objects for API
4. **Builder Pattern**: Entity creation (Lombok)
5. **Factory Pattern**: Security configuration
6. **Strategy Pattern**: Password encoding strategies

### Best Practices
- ✅ Dependency Injection
- ✅ Exception handling with global handlers
- ✅ Validation at DTO level
- ✅ Logging with SLF4J
- ✅ Separate entity and DTO layers
- ✅ Transaction management
- ✅ Database migrations

---

## ⚠️ Issues & Recommendations

### Critical Issues

1. **Port Conflict**
   - **Issue**: Assignment Service and Ticket Service both use port 8083
   - **Fix**: Change Assignment Service to port 8086
   - **Impact**: Both services cannot run simultaneously

2. **Incomplete Services**
   - Assignment Service: Needs full implementation
   - Notification Service: Needs controllers and business logic
   - Reporting Service: Needs analytics implementation

### Recommendations

1. **Service Communication**
   - Consider async messaging (RabbitMQ/Kafka) for notifications
   - Implement Circuit Breaker pattern (Resilience4j)
   - Add distributed tracing (Zipkin/Jaeger)

2. **Security**
   - Implement API rate limiting at Gateway
   - Add request/response encryption for sensitive data
   - Implement OAuth2 for third-party integrations

3. **Observability**
   - Add centralized logging (ELK Stack)
   - Implement metrics collection (Prometheus)
   - Add distributed tracing

4. **Database**
   - Consider read replicas for reporting queries
   - Implement database connection pooling tuning
   - Add database backup strategies

5. **Testing**
   - Add integration tests for service communication
   - Implement contract testing (Pact)
   - Add load testing scenarios

6. **Deployment**
   - Dockerize all services
   - Create Docker Compose for local development
   - Prepare Kubernetes manifests for production

7. **Configuration**
   - Move to Spring Cloud Config Server
   - Implement secret management (Vault/AWS Secrets Manager)
   - Add configuration refresh without restart

---

## 📈 Scalability Considerations

### Current Scalability Features
- ✅ Stateless services (JWT-based)
- ✅ Database-per-service (horizontal scaling)
- ✅ Load balancing via Gateway
- ✅ Connection pooling configured

### Future Scalability Enhancements
- Horizontal scaling via multiple service instances
- Caching layer (Redis) for frequently accessed data
- CDN for static assets
- Database read replicas for reporting

---

## 🎯 Summary

### Strengths
1. ✅ Well-structured microservices architecture
2. ✅ Proper separation of concerns
3. ✅ Security-first approach (JWT, Argon2)
4. ✅ Service discovery implementation
5. ✅ API Gateway pattern correctly implemented
6. ✅ Database migrations with Flyway
7. ✅ Comprehensive documentation (Swagger)
8. ✅ Environment-based configuration

### Areas for Improvement
1. ⚠️ Port conflict resolution needed
2. ⚠️ Complete implementation of Assignment, Notification, and Reporting services
3. 🔄 Add async communication patterns
4. 🔄 Implement observability stack
5. 🔄 Add comprehensive testing strategy
6. 🔄 Prepare containerization and orchestration

### Overall Assessment
The architecture is **well-designed** and follows microservices best practices. The core services (User and Ticket) are fully implemented with proper security, validation, and error handling. The infrastructure (Service Discovery and API Gateway) is correctly configured. With completion of remaining services and addressing the port conflict, the system will be production-ready.

---

## 📚 Additional Resources

- **Setup Guide**: `DEVELOPMENT_SETUP.md`
- **Microservices Setup**: `MICROSERVICES_SETUP.md`
- **Phase Guides**: `PHASE_*_EXECUTION_GUIDE.md`
- **Troubleshooting**: `TROUBLESHOOTING_TICKET_CREATION.md`

---

**Analysis Date**: 2024  
**System Version**: 0.0.1-SNAPSHOT  
**Architecture Pattern**: Microservices with Service Mesh

