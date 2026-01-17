# Task Service

The Task Service is a core component of the TaskGo application, responsible for managing the lifecycle of tasks. It handles task creation, updates, and retrieval, while ensuring data consistency and publishing events for asynchronous processing.

## Technologies & Dependencies

Built with **Java 25** and **Spring Boot 4.x**.

Build Stabilized:
- **Spring Boot 3.4.1**: Corrected the Spring Boot version and fixed invalid starters in build.gradle.
- **Java 21 Compatibility**: Configured the build to use Java 21 language level on the Java 25 environment to ensure compatibility with Spring's metadata reader (ASM).


Key dependencies:
- **Spring WebMVC**: For exposing RESTful APIs.
- **Spring Data JPA**: For database interaction and persistence.
- **Spring AMQP (RabbitMQ)**: For publishing domain events.

## Architecture

The service follows a **Hexagonal Architecture (Ports and Adapters)** to isolate business logic from infrastructure details.

```
task-service
└── src/main/java/com/taskgo/taskservice
    ├── application          # Application Service / Handlers (Orchestration)
    │   ├── CreateTaskHandler.java
    │   ├── FilterTasksHandler.java
    │   ├── UpdateTaskHandler.java
    │   └── OutboxReplayService.java
    ├── domain               # Core Business Logic
    │   ├── event            # Domain Events
    │   ├── model            # Domain Entities (Task.java)
    │   ├── port             # Interfaces (Ports)
    │   └── service          # Domain Services (TaskCreator, TaskFilter, TaskUpdater)
    └── infrastructure       # Adapters (Rest, Persistence, Messaging)
        ├── messaging        # RabbitMQ Publisher
        ├── repository       # JPA Repositories
        ├── rest             # REST Controllers
        └── scheduler        # Outbox Relay and Replay
```

## Features & Workflow

### 1. Create Task
- **Endpoint**: `POST /tasks`
- **Logic**: Orchestrated by `CreateTaskHandler` and `TaskCreator`.
- **Validation**: Validates user ownership.
- **Event**: Publishes `TaskCreatedEvent` to RabbitMQ.

### 2. Update Task
- **Endpoint**: `PUT /tasks/{id}`
- **Logic**: Orchestrated by `UpdateTaskHandler` using `TaskUpdater`.
- **Event**: Publishes `TaskUpdatedEvent` to RabbitMQ.

### 3. Filter & List Tasks
- **Endpoint**: `GET /tasks` (Accepts filter criteria in body)
- **Logic**: Uses `TaskFilter` and `TaskReadRepository`.
- **Capabilities**: Supports filtering tasks based on dynamic criteria (JPA Specifications).

### 4. Delete Task
- **Endpoint**: `DELETE /tasks/{id}`
- **Logic**: Orchestrated by `DeleteTaskHandler` using `TaskDeleter`.
- **Event**: Publishes `TaskDeletedEvent` to RabbitMQ.

### 5. Admin Outbox Replay
- **Endpoint**: `POST /admin/outbox/replay/failed`
- **Logic**: Uses `OutboxReplayService` to replay failed events.
- **Capabilities**: Manually trigger replay of failed events.

### 6. Admin Outbox Replay by ID
- **Endpoint**: `POST /admin/outbox/replay/{id}`
- **Logic**: Uses `OutboxReplayService` to replay a specific failed event.
- **Capabilities**: Manually trigger replay of a specific failed event.

### 7. Admin Outbox Reset Retry Count
- **Endpoint**: `POST /admin/outbox/replay/reset/{id}`
- **Logic**: Uses `OutboxReplayService` to reset the retry count for a specific failed event.
- **Capabilities**: Manually reset the retry count for a specific failed event.

### 8. Admin Outbox Replay by Date Range
- **Endpoint**: `POST /admin/outbox/replay/date-range`
- **Logic**: Uses `OutboxReplayService` to replay events within a date range.
- **Capabilities**: Manually trigger replay of events within a date range.

### 9. Admin Outbox Status
- **Endpoint**: `GET /admin/outbox/status`
- **Logic**: Uses `OutboxReplayService` to get the status of the outbox.
- **Capabilities**: Get the status of the outbox.

### 10. Admin Outbox List
- **Endpoint**: `GET /admin/outbox/list`
- **Logic**: Uses `OutboxReplayService` to list all outbox events.
- **Capabilities**: List all outbox events.



## Event Driven Architecture

The service publishes domain events to RabbitMQ via a transactional outbox pattern:

```
[ Task Service ] --(outbox)--> [ Outbox Relay ] --(RabbitMQ)--> Consumers
    |                                           |
    |                                           +-> task-created   -> Notification Service
    |                                           |                   -> Analytics Service
    |                                           |
    |                                           +-> task-updated   -> Audit/History Service
    |                                           |
    |                                           +-> task-deleted   -> Archive Service
```

### Event Publishing Flow
1. **Domain Events**: `TaskCreatedEvent`, `TaskUpdatedEvent`, `TaskDeletedEvent`
2. **Outbox**: Events stored atomically in `outbox` table within business transactions
3. **Relay**: `OutboxRelay` polls every 5 seconds, publishes to RabbitMQ
4. **Exchange**: `task-exchange` with routing keys `task-created`, `task-updated`, `task-deleted`
5. **Retry**: Failed events retry with exponential backoff (max 3 attempts)
6. **Replay**: Admin endpoints support manual replay of failed events

## API Endpoints

| Method | Endpoint | Description | Request Body |
| `POST` | `/tasks` | Create a new task | `TaskDto` |
| `PUT` | `/tasks/{id}` | Update an existing task | `UpdateTaskRequestDto` |
| `GET` | `/tasks` | List tasks with filters | `TasksRequestsDto` |
| `DELETE` | `/tasks/{id}` | Delete a task | None |
| `POST` | `/admin/outbox/replay/failed` | Replay failed outbox events | None |
| `POST` | `/admin/outbox/replay/{id}` | Replay a specific outbox event | None |
| `POST` | `/admin/outbox/replay/reset/{id}` | Reset retry count for a specific outbox event | None |
| `POST` | `/admin/outbox/replay/date-range` | Replay outbox events within a date range | `startDate` and `endDate` |
| `GET` | `/admin/outbox/status` | Get outbox status | None |
| `GET` | `/admin/outbox/list` | List all outbox events | None |
