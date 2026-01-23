# User Service

A production-ready microservice for user management, authentication, and authorization in the TaskGo ecosystem. Built with **Java 21**, **Spring Boot 3.4.1**.

## 📋 Overview

The User Service provides comprehensive user management capabilities including:
- **User Registration & Authentication** with JWT tokens
- **Profile Management** with role-based access control
- **Password Management** with secure encryption
- **Admin Operations** for user lifecycle management
- **Soft Delete** functionality with audit trails
- **Event-Driven Architecture** with RabbitMQ integration

## 🛠️ Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 21 | Runtime environment |
| **Spring Boot** | 3.4.1 | Application framework |
| **Spring Security** | 6.x | Authentication & authorization |
| **Spring Data JPA** | 3.x | Database operations |
| **RabbitMQ** | 3.x | Message queuing |
| **PostgreSQL** | 15+ | Production database |
| **H2** | 2.x | Development database |
| **Redis** | 7+ | Caching & rate limiting |
| **Docker** | Latest | Containerization |

## 🏗️ Architecture

### Domain-Driven Design (DDD)

```
userservice/
├── src/main/java/com/taskgo/userservice/
│   ├── application/          # Application Layer
│   │   ├── command/          # Command handlers
│   │   ├── query/            # Query handlers (CQRS)
│   │   └── service/          # Application services
│   ├── domain/               # Domain Layer
│   │   ├── model/            # Aggregates & value objects
│   │   ├── service/          # Domain services
│   │   ├── port/             # Repository ports
│   │   └── exception/        # Domain exceptions
│   └── infrastructure/       # Infrastructure Layer
│       ├── persistence/      # Database adapters
│       ├── rest/            # REST controllers
│       ├── messaging/       # Event publishing
│       ├── security/        # Security configuration
│       └── configuration/   # Infrastructure config
```

### Key Patterns

- **Hexagonal Architecture**: Clean separation of concerns
- **CQRS**: Separate read/write operations
- **Event Sourcing**: Domain events for audit trails
- **Transactional Outbox**: Reliable event publishing
- **Soft Delete**: Data retention with status management

## 🏗️ Architecture Diagram

                [ HTTP Client ]
                        |
                        v
                [ JWT Filter ]
                        |
                        v
                [ REST Controller ]
                        |
                        v
                [ Command Handler ]
                        |
                        v
                [ User Domain ]
                        |
        ---------------------------------------------
        |                   |                       |
        v                   v                       v
    [ Repository ]   [ Event Publisher ]   [ Password Validator ]
        |                   |                       |
        v                   v                       v
    [ Database ]    [ RabbitMQ ]          [ Security Service ]

### How to Read This Diagram

- **HTTP Client:** Sends requests with JWT authentication
- **JWT Filter:** Validates tokens and extracts user context
- **REST Controller:** Handles HTTP requests and responses
- **Command Handler:** Orchestrates business operations
- **User Domain:** Core business logic and validation
- **Repository:** Database operations with JPA
- **Event Publisher:** Publishes domain events to RabbitMQ
- **Password Validator:** Ensures password security policies
- **Security Service:** Handles authentication and authorization

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/v1
```

### Authentication
All endpoints (except registration) require JWT authentication:

```bash
# Get token
curl -X POST "http://localhost:8080/api/v1/users/authenticate" \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@taskgo.com","password":"AnotherUserP@ssw0rd!2024"}'

# Use token
curl -X GET "http://localhost:8080/api/v1/users" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Core Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `POST` | `/users` | Register new user | ❌ |
| `POST` | `/users/authenticate` | Authenticate user | ❌ |
| `GET` | `/users/{id}` | Get user profile | ✅ |
| `GET` | `/users` | List users (admin) | 🔒 |
| `PUT` | `/users/{id}` | Update profile | ✅ |
| `DELETE` | `/users/{id}` | Delete user | ✅ |
| `POST` | `/users/{id}/change-password` | Change password | ✅ |

### Admin Endpoints

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `POST` | `/admin/users` | Create admin user | 🔒 |
| `POST` | `/admin/users/{id}/activate` | Activate user | 🔒 |
| `POST` | `/admin/users/{id}/suspend` | Suspend user | 🔒 |
| `GET` | `/admin/outbox/status` | Outbox status | 🔒 |
| `POST` | `/admin/outbox/replay` | Replay failed events | 🔒 |

## 🔧 Configuration

### Environment Profiles

- **local**: Development with H2 database
- **docker**: Docker deployment with PostgreSQL
- **prod**: Production with PostgreSQL + Redis
- **test**: Testing configuration

### Key Configuration Files

- `application.yml` - Main configuration
- `application-docker.yml` - Docker deployment
- `application-prod.yml` - Production settings

### Database Configuration

```yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/taskgo_users
    username: sa
    password: 
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
  flyway:
    enabled: true
    locations: classpath:db/migration
```

## 🧪 Testing

### Run All Tests

```bash
# Unit tests
./gradlew test

# Integration tests
./gradlew integrationTest

# API tests
./test-endpoints.sh
```

### Test Coverage

- ✅ **Unit Tests**: Domain logic, services, utilities
- ✅ **Integration Tests**: Database, messaging, security
- ✅ **API Tests**: All endpoints with authentication/authorization
- ✅ **Contract Tests**: Event publishing and consumption

### Test Data

Default admin user for testing:
- **Email**: `admin@taskgo.com`
- **Password**: `AnotherUserP@ssw0rd!2024`

## 🚀 Deployment

### Docker Deployment

```bash
# Build image
docker build -t taskgo/userservice .

# Run with Docker Compose
docker-compose up -d
```

### Production Deployment

```bash
# Build JAR
./gradlew clean build

# Run with JVM optimizations
java -Xms512m -Xmx2g \
     -XX:+UseG1GC \
     -XX:+UseContainerSupport \
     -jar build/libs/userservice-0.0.1-SNAPSHOT.jar
```

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | Environment profile | `local` |
| `DB_HOST` | Database host | `localhost` |
| `DB_PORT` | Database port | `5432` |
| `RABBITMQ_HOST` | RabbitMQ host | `localhost` |
| `REDIS_HOST` | Redis host | `localhost` |
| `JWT_SECRET` | JWT signing key | `default-secret` |

## 📊 Monitoring & Observability

### Health Checks

```bash
# Application health
curl http://localhost:8080/actuator/health

# Detailed health
curl http://localhost:8080/actuator/health/diskSpace
```

### Metrics

```bash
# Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Application metrics
curl http://localhost:8080/actuator/metrics
```

### Logging

Structured JSON logging with:
- **Request/Response tracing**
- **Error tracking**
- **Performance metrics**
- **Security events**

## 🔒 Security Features

### Authentication & Authorization

- **JWT-based stateless authentication**
- **Role-based access control (RBAC)**
- **Password encryption with BCrypt**
- **Rate limiting with Redis**
- **CORS configuration**

### Security Headers

- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `X-XSS-Protection: 1; mode=block`
- `Strict-Transport-Security`

### Password Policy

- **Minimum length**: 8 characters
- **Complexity**: Uppercase, lowercase, numbers, special chars
- **Encryption**: BCrypt with strength 12

## 📈 Performance

### Caching Strategy

- **L1 Cache**: Caffeine (in-memory)
- **L2 Cache**: Redis (distributed)
- **Cache TTL**: Configurable per entity
- **Cache invalidation**: Event-driven

### Database Optimization

- **Connection pooling**: HikariCP
- **Query optimization**: JPA specifications
- **Indexing strategy**: Optimized for common queries
- **Pagination**: Efficient offset-based

### Resilience

- **Circuit breakers**: Resilience4j
- **Retry mechanisms**: Configurable policies
- **Bulkhead pattern**: Resource isolation
- **Graceful degradation**: Fallback responses

## 🔄 Event-Driven Architecture

### Domain Events

- `UserCreatedEvent` - New user registration
- `UserAuthenticatedEvent` - Successful login
- `UserUpdatedEvent` - Profile updates
- `UserDeletedEvent` - User deletion
- `PasswordChangedEvent` - Password changes
- `UserStatusChangedEvent` - Status updates

### Event Publishing

- **Transactional outbox**: Reliable delivery
- **Dead letter queue**: Failed event handling
- **Event replay**: Admin recovery tools
- **Schema evolution**: Versioned events

## 🛠️ Development Guide

### Code Style

- **Java 21 features**: Records, pattern matching, sealed classes
- **Clean Code**: SOLID principles, DDD patterns
- **Documentation**: Comprehensive JavaDoc
- **Testing**: TDD approach with high coverage

### Adding New Features

1. **Domain Layer**: Define aggregates, value objects, events
2. **Application Layer**: Implement use cases, command handlers
3. **Infrastructure Layer**: Add repositories, controllers, adapters
4. **Testing**: Unit, integration, and API tests
5. **Documentation**: Update API docs and README

### Common Commands

```bash
# Clean build
./gradlew clean build

# Run with specific profile
./gradlew bootRun --args='--spring.profiles.active=prod'

# Generate dependency tree
./gradlew dependencies

# Check for updates
./gradlew dependencyUpdates
```

## 🐛 Troubleshooting

### Common Issues

**Database Connection Issues**
```bash
# Check database connectivity
curl http://localhost:8080/actuator/health/db
```

**Authentication Failures**
```bash
# Verify JWT secret
grep jwt.secret application.yml
```

**Event Publishing Issues**
```bash
# Check RabbitMQ status
curl http://localhost:8080/actuator/health/rabbitmq
```

### Debug Mode

```bash
# Enable debug logging
./gradlew bootRun --args='--logging.level.com.taskgo.userservice=DEBUG'
```

## 📝 Changelog

### v0.0.1-SNAPSHOT

- ✅ Complete DDD implementation
- ✅ JWT authentication & authorization
- ✅ Event-driven architecture
- ✅ Soft delete functionality
- ✅ Admin operations
- ✅ Comprehensive testing suite
- ✅ Production-ready configuration
