# Task Service

The Task Service is a core component of the TaskGo application, responsible for managing the lifecycle of tasks. It handles task creation, updates, and retrieval, while ensuring data consistency and publishing events for asynchronous processing.

## Technologies & Dependencies

Built with **Java 25** and **Spring Boot 4.x**.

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
    │   └── UpdateTaskHandler.java
    ├── domain               # Core Business Logic
    │   ├── event            # Domain Events
    │   ├── model            # Domain Entities (Task.java)
    │   ├── port             # Interfaces (Ports)
    │   └── service          # Domain Services (TaskCreator, TaskFilter, TaskUpdater)
    └── infrastructure       # Adapters (Rest, Persistence, Messaging)
        ├── messaging        # RabbitMQ Publisher
        ├── repository       # JPA Repositories
        └── rest             # REST Controllers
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

## Event Driven Architecture

The service interacts with other components via RabbitMQ:

```
[ Task Service ]
    |
    +---> Publishes `TaskCreatedEvent`
    |       |-> Notification Service
    |       |-> Analytics Service
    |
    +---> Publishes `TaskUpdatedEvent`
            |-> Audit/History Service
```

## API Endpoints

| Method | Endpoint | Description | Request Body |
| `POST` | `/tasks` | Create a new task | `TaskDto` |
| `PUT` | `/tasks/{id}` | Update an existing task | `UpdateTaskRequestDto` |
| `GET` | `/tasks` | List tasks with filters | `TasksRequestsDto` |
