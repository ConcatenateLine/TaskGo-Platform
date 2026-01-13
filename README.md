# TaskGo Microservices Reference

## Overview

This repository serves as a comprehensive learning and example project for the TaskGo microservices architecture. It provides clear explanations, example code, and a structured learning path to help you understand and build microservices using Spring Boot.

## Architecture Diagram

```
                [ Client / Frontend ]
                         |
                         v
                 [ API Gateway ]
                         |
     -----------------------------------------
     |                   |                   |
     v                   v                   v
 [ Task Service ]   [ User Service ]   [ Notification Service ]
     |                   |                   |
     |                   |                   |
     |                   |                   |
     |                   |                   |
     ----------- Service Communication ------------
                         |
                 [ Auth Service ]
                         |
                 [ Database(s) ]

```

### How to Read This Diagram

- **Client / Frontend:** Your app or UI sends all requests through the API Gateway.

- **API Gateway:** Routes requests to the correct microservice, handles load balancing, and enforces security.

- **Task Service:** Manages tasks (CRUD, completion, deadlines).

- **User Service:** Manages users and their profiles.

- **Notification Service:** Sends reminders or updates asynchronously.

- **Auth Service:** Handles login, JWT tokens, and user authentication.

- **Databases:** Each service can have its own database (recommended), or start with one shared DB for learning.

## Microservice Breakdown

### Task Service

- CRUD operations for tasks

- Endpoints: ``/tasks``, ``/tasks/{id}``, ``/tasks/{id}/complete``

### User Service

- Manage users and profiles

- Endpoints: ``/users``, ``/users/{id}/tasks``

### Notification Service

- Send reminders or updates

- Endpoints: ``/notifications/send``, ``/notifications/{taskId}``

### API Gateway

- Entry point for clients

- Routes requests to services

- Handles load balancing and security

### Auth Service

- JWT/OAuth2 authentication

- Endpoints: ``/auth/login``, ``/auth/register``

### Databases

- Each service can have its own DB (recommended)

- For learning, start with one shared DB

## Learning Path

1. Start with Task Service + User Service (REST controllers, repositories).

2. Add API Gateway for routing.

3. Introduce communication between services.

4. Containerize with Docker.

5. Add Notification Service with async messaging.

6. Secure with JWT authentication.

Example Controller (Task Service)

```java

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public Task create(@RequestBody Task task) {
        return service.createTask(task);
    }

    @GetMapping("/{id}")
    public Optional<Task> getTask(@PathVariable Long id) {
        return service.getTaskById(id);
    }

    @PutMapping("/{id}/complete")
    public Task completeTask(@PathVariable Long id) {
        return service.completeTask(id);
    }
}

```

## Key Learning Concepts

- Spring Boot REST Controllers: Each microservice exposes its own REST API.

- Spring Data JPA: Simplify repositories for persistence.

- Service Communication: Use REST calls (via RestTemplate or WebClient) or messaging (Kafka/RabbitMQ).

- API Gateway: Central routing, load balancing, and security.

- Configuration Management: Spring Cloud Config for shared configs.

- Service Discovery: Eureka or Consul to register and discover services.

- Containerization: Package each microservice in Docker for isolation.

- Observability: Add logging, metrics (Micrometer), and tracing (Zipkin).

## Coding Practices

- **Layered Structure:** Keep controller → service → repository separation strict. It enforces clarity and makes testing easier.

- **DTOs & Mappers:** Use DTOs for API responses and MapStruct for mapping. This avoids leaking entity details.

- **Validation:** Apply @Valid and @NotNull annotations in controllers to practice input validation.

- **Error Handling:** Implement a @ControllerAdvice class for consistent error responses (errors without stacktrace).

## Security & Observability

- **JWT Authentication:** Add a simple Auth service to practice Spring Security.

- **Logging & Metrics:** Use Micrometer + Prometheus/Grafana for monitoring. Even basic logs will teach you observability.

- **Tracing:** Integrate Zipkin or Sleuth to see how requests flow across services.

## Learning Milestones

- **Milestone 1:** Build Task Service with CRUD endpoints and persistence.

- **Milestone 2:** Add User Service and make Task Service validate task ownership.

- **Milestone 3:** Introduce API Gateway and route traffic.

- **Milestone 4:** Add Notification Service with async messaging (RabbitMQ/Kafka).

- **Milestone 5:** Secure everything with JWT.

- **Milestone 6:** Containerize with Docker Compose and run all services together.

## Learning Mindset

- Treat each service as a mini‑project: document endpoints, DB schema, and decisions.

- Keep reference diagrams updated as you expand.

- Practice manual scaffolding first — it builds intuition before you experiment with generators.

This repository is designed to guide you step-by-step through building and understanding a microservices architecture with practical examples and clear explanations. Feel free to explore, modify, and expand the code as you learn.

