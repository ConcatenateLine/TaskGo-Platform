# User Service

The User Service is a foundational component of the TaskGo application, responsible for managing user identities, authentication, and profiles. It handles user registration, authentication, profile management, and publishes events for cross-service communication while ensuring data consistency and security.

## Technologies & Dependencies

Built with **Java 25** and **Spring Boot 4.x**.

Build Stabilized:
- **Spring Boot 3.4.1**: Corrected the Spring Boot version and fixed invalid starters in build.gradle.
- **Java 21 Compatibility**: Configured the build to use Java 21 language level on the Java 25 environment to ensure compatibility with Spring's metadata reader (ASM).

Key dependencies:
- **Spring WebMVC**: For exposing RESTful APIs.
- **Spring Data JPA**: For database interaction and persistence.
- **Spring AMQP (RabbitMQ)**: For publishing domain events.
- **Spring Security**: For authentication and authorization.
- **Password Encryption**: BCrypt for secure password hashing.
- **JWT Support**: For token-based authentication (future enhancement).

## Architecture

The service follows a **Hexagonal Architecture (Ports and Adapters)** to isolate business logic from infrastructure details, consistent with the Task Service pattern.

```
user-service
└── src/main/java/com/taskgo/userservice
    ├── application          # Application Service / Handlers (Orchestration)
    │   ├── CreateUserHandler.java
    │   ├── UpdateUserHandler.java
    │   ├── AuthenticateUserHandler.java
    │   ├── GetUserHandler.java
    │   ├── ListUsersHandler.java
    │   └── OutboxReplayService.java
    ├── domain               # Core Business Logic
    │   ├── event            # Domain Events
    │   ├── model            # Domain Entities (User.java)
    │   ├── port             # Interfaces (Ports)
    │   └── service          # Domain Services (UserCreator, UserAuthenticator, UserUpdater)
    └── infrastructure       # Adapters (Rest, Persistence, Messaging)
        ├── messaging        # RabbitMQ Publisher
        ├── repository       # JPA Repositories
        ├── rest             # REST Controllers
        ├── security         # Security Configuration
        └── scheduler        # Outbox Relay and Replay
```

## Features & Workflow

### 1. User Registration
- **Endpoint**: `POST /users`
- **Logic**: Orchestrated by `CreateUserHandler` and `UserCreator`.
- **Validation**: Validates email uniqueness, password strength, and required fields.
- **Security**: Passwords are hashed using BCrypt before storage.
- **Event**: Publishes `UserCreatedEvent` to RabbitMQ.

### 2. User Authentication
- **Endpoint**: `POST /users/authenticate`
- **Logic**: Orchestrated by `AuthenticateUserHandler` and `UserAuthenticator`.
- **Validation**: Validates credentials against stored hash.
- **Response**: Returns authentication tokens or user session data.
- **Event**: Publishes `UserAuthenticatedEvent` to RabbitMQ.

### 3. Update User Profile
- **Endpoint**: `PUT /users/{id}`
- **Logic**: Orchestrated by `UpdateUserHandler` using `UserUpdater`.
- **Authorization**: Users can only update their own profiles (or admin override).
- **Event**: Publishes `UserUpdatedEvent` to RabbitMQ.

### 4. Get User Profile
- **Endpoint**: `GET /users/{id}`
- **Logic**: Uses `GetUserHandler` and `UserReadRepository`.
- **Authorization**: Returns public profile information; requires authentication for private data.

### 5. List Users
- **Endpoint**: `GET /users` (Accepts filter criteria in body)
- **Logic**: Uses `ListUsersHandler` and `UserReadRepository`.
- **Capabilities**: Supports filtering users based on dynamic criteria (JPA Specifications).
- **Authorization**: Admin-only access for full user listing.

### 6. Delete User (Soft Delete)
- **Endpoint**: `DELETE /users/{id}`
- **Logic**: Orchestrated by `DeleteUserHandler` using `UserDeleter`.
- **Authorization**: Users can delete their own account; admin can delete any account.
- **Event**: Publishes `UserDeletedEvent` to RabbitMQ.

### 7. Change Password
- **Endpoint**: `POST /users/{id}/change-password`
- **Logic**: Validates current password and updates to new hash.
- **Security**: Requires current password verification.
- **Event**: Publishes `PasswordChangedEvent` to RabbitMQ.

### 8. Admin User Management
- **Endpoint**: `POST /admin/users/{id}/activate` - Activate suspended user
- **Endpoint**: `POST /admin/users/{id}/suspend` - Suspend user account
- **Endpoint**: `GET /admin/users` - List all users with full details
- **Authorization**: Admin-only endpoints with enhanced logging

### 9. Admin Outbox Replay
- **Endpoint**: `POST /admin/outbox/replay/failed`
- **Logic**: Uses `OutboxReplayService` to replay failed events.
- **Capabilities**: Manually trigger replay of failed events.

### 10. Admin Outbox Operations
- **Endpoint**: `POST /admin/outbox/replay/{id}` - Replay specific event
- **Endpoint**: `POST /admin/outbox/replay/reset/{id}` - Reset retry count
- **Endpoint**: `POST /admin/outbox/replay/date-range` - Replay by date range
- **Endpoint**: `GET /admin/outbox/status` - Get outbox status
- **Endpoint**: `GET /admin/outbox/list` - List all outbox events

## Event Driven Architecture

The service publishes domain events to RabbitMQ via a transactional outbox pattern:

```
[ User Service ] --(outbox)--> [ Outbox Relay ] --(RabbitMQ)--> Consumers
     |                                           |
     |                                           +-> user-created   -> Notification Service
     |                                           |                   -> Analytics Service
     |                                           |
     |                                           +-> user-updated   -> Task Service (profile sync)
     |                                           |                   -> Audit Service
     |                                           |
     |                                           +-> user-deleted   -> Archive Service
     |                                           |                   -> Task Service (cascade delete)
     |                                           |
     |                                           +-> user-authenticated -> Security Service
     |                                           |                       -> Audit Service
     |                                           |
     |                                           +-> password-changed -> Security Service
```

### Event Publishing Flow
1. **Domain Events**: `UserCreatedEvent`, `UserUpdatedEvent`, `UserDeletedEvent`, `UserAuthenticatedEvent`, `PasswordChangedEvent`
2. **Outbox**: Events stored atomically in `outbox` table within business transactions
3. **Relay**: `OutboxRelay` polls every 5 seconds, publishes to RabbitMQ
4. **Exchange**: `user-exchange` with routing keys `user-created`, `user-updated`, `user-deleted`, `user-authenticated`, `password-changed`
5. **Retry**: Failed events retry with exponential backoff (max 3 attempts)
6. **Replay**: Admin endpoints support manual replay of failed events

## Security Architecture

### Authentication & Authorization
- **Password Hashing**: BCrypt with configurable strength (default 10)
- **Session Management**: JWT tokens for stateless authentication (future enhancement)
- **Role-Based Access**: USER, ADMIN roles with method-level security
- **Account Locking**: Temporary account suspension for security violations

### Data Privacy
- **PII Protection**: Sensitive data encryption at rest
- **Data Minimization**: Only necessary profile data stored
- **GDPR Compliance**: Right to be forgotten implemented via soft delete
- **Audit Logging**: All profile changes tracked with user context

### Security Headers
- **CORS**: Configurable cross-origin resource sharing
- **CSRF**: Cross-site request forgery protection
- **Security Headers**: HSTS, X-Frame-Options, etc.

## API Endpoints

| Method | Endpoint | Description | Request Body | Authorization |
|--------|----------|-------------|--------------|---------------|
| `POST` | `/users` | Register new user | `CreateUserRequestDto` | Public |
| `POST` | `/users/authenticate` | Authenticate user | `AuthenticateUserRequestDto` | Public |
| `GET` | `/users/{id}` | Get user profile | None | Authenticated |
| `PUT` | `/users/{id}` | Update user profile | `UpdateUserRequestDto` | Owner/Admin |
| `DELETE` | `/users/{id}` | Delete user account | None | Owner/Admin |
| `POST` | `/users/{id}/change-password` | Change password | `ChangePasswordRequestDto` | Owner |
| `GET` | `/users` | List users (filtered) | `ListUsersRequestDto` | Admin |
| `POST` | `/admin/users/{id}/activate` | Activate user | None | Admin |
| `POST` | `/admin/users/{id}/suspend` | Suspend user | None | Admin |
| `GET` | `/admin/users` | List all users | None | Admin |
| `POST` | `/admin/outbox/replay/failed` | Replay failed events | None | Admin |
| `POST` | `/admin/outbox/replay/{id}` | Replay specific event | None | Admin |
| `POST` | `/admin/outbox/replay/reset/{id}` | Reset retry count | None | Admin |
| `POST` | `/admin/outbox/replay/date-range` | Replay by date range | `DateRangeRequestDto` | Admin |
| `GET` | `/admin/outbox/status` | Get outbox status | None | Admin |
| `GET` | `/admin/outbox/list` | List outbox events | None | Admin |

## Domain Model Design

### Core Aggregate: User
```java
public class User {
    private UserId id;
    private Email email;
    private EncryptedPassword password;
    private UserProfile profile;
    private UserStatus status;
    private List<Role> roles;
    private Long version; // Optimistic locking
    
    // Factory method
    public static User create(CreateUserCommand command) { ... }
    
    // Business methods
    public void authenticate(String password) { ... }
    public void updateProfile(UpdateUserCommand command) { ... }
    public void changePassword(String currentPassword, String newPassword) { ... }
    public void suspend() { ... }
    public void activate() { ... }
    public void delete() { ... }
}
```

### Value Objects
- `UserId`: User identity with UUID generation
- `Email`: Email validation and normalization
- `EncryptedPassword`: BCrypt hash management
- `UserProfile`: User profile information (name, avatar, preferences)
- `UserStatus`: ACTIVE, SUSPENDED, DELETED
- `Role`: USER, ADMIN with permission sets

### Domain Events
- `UserCreatedEvent`: New user registration with profile data
- `UserUpdatedEvent`: Profile changes with full state snapshot
- `UserDeletedEvent`: User account deletion with GDPR compliance
- `UserAuthenticatedEvent`: Successful authentication with session context
- `PasswordChangedEvent`: Password update for security audit

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    avatar_url VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted_at TIMESTAMP
);
```

### User Roles Table
```sql
CREATE TABLE user_roles (
    user_id UUID REFERENCES users(id),
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id, role)
);
```

### Outbox Table (for event publishing)
```sql
CREATE TABLE outbox (
    id UUID PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    event_payload TEXT NOT NULL,
    aggregate_id UUID NOT NULL,
    aggregate_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count INTEGER NOT NULL DEFAULT 0,
    max_retries INTEGER NOT NULL DEFAULT 3,
    next_retry_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    processed_at TIMESTAMP,
    error_message TEXT
);
```

## Configuration Management

### Application Properties
```properties
# Database Configuration
spring.datasource.url=jdbc:h2:mem:userservice
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Flyway Migrations
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true

# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# Security Configuration
app.security.password-strength=10
app.security.jwt.secret=${JWT_SECRET:default-secret}
app.security.jwt.expiration=86400000

# Outbox Configuration
outbox.relay.fixed-delay=5000
outbox.relay.max-attempts=3
outbox.relay.backoff-multiplier=2.0

# Rate Limiting
rate-limiter.capacity=100
rate-limiter.tokens-per-minute=100
```

## Testing Strategy

### Unit Tests
- Domain logic testing for User aggregate
- Value object validation testing
- Domain service business rule testing
- Event publishing verification

### Integration Tests
- Repository layer testing with H2 database
- Event publishing to RabbitMQ
- Security configuration testing
- API endpoint testing with Spring MockMvc

### Security Tests
- Authentication flow testing
- Authorization boundary testing
- Password strength validation
- Account suspension/activation testing

## Monitoring & Observability

### Metrics
- User registration counts
- Authentication success/failure rates
- Password change frequency
- Account suspension events
- Outbox event processing metrics

### Distributed Tracing
- User registration flow tracing
- Authentication request tracing
- Profile update tracing
- Event publishing tracing

### Health Checks
- Database connectivity
- RabbitMQ connectivity
- Security service health
- Outbox relay health

## Deployment Considerations

### Security
- Environment variable management for secrets
- TLS/SSL configuration for endpoints
- Database encryption at rest
- Log sanitization for PII

### Scaling
- Horizontal scaling support via stateless design
- Database connection pooling configuration
- RabbitMQ queue optimization
- Caching layer for user profiles

### Backup & Recovery
- Database backup strategies
- Event replay for disaster recovery
- User data export for GDPR compliance
- Account restoration procedures

## Integration Points

### Service Dependencies
- **Task Service**: Consumes user events for task ownership
- **Notification Service**: Consumes user events for email/SMS notifications
- **Analytics Service**: Consumes user events for user behavior analytics
- **Security Service**: Consumes authentication events for security monitoring

### External Integrations
- **Email Service**: For user verification and notifications
- **Avatar Storage**: For profile image management
- **Audit Service**: For compliance and security logging

## Future Enhancements

### Authentication Enhancements
- Single Sign-On (SSO) support
- OAuth2/OpenID Connect implementation

### Profile Features
- User preferences management
- Theme and localization settings
- Account recovery workflows

### Advanced Security
- Device management and trust
- Anomaly detection for authentication
- IP-based access restrictions

### API Enhancements
- WebSocket for real-time notifications
- Rate limiting per user
- API versioning strategy

This architecture provides a solid foundation for user management in the TaskGo ecosystem, ensuring security, scalability, and maintainability while following the established patterns from the Task Service implementation.
