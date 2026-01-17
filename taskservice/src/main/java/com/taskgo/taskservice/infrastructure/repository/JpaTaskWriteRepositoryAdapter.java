package com.taskgo.taskservice.infrastructure.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;
import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.TaskStatus;
import com.taskgo.taskservice.domain.port.repository.TaskWriteRepository;
import com.taskgo.taskservice.infrastructure.repository.entity.TaskEntity;

import com.taskgo.taskservice.infrastructure.repository.entity.OutboxEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.taskservice.domain.event.TaskCreatedEvent;
import com.taskgo.taskservice.domain.event.TaskUpdatedEvent;
import com.taskgo.taskservice.domain.event.TaskDeletedEvent;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JpaTaskWriteRepositoryAdapter implements TaskWriteRepository {
  private final SpringDataTaskRepository repository;
  private final JpaOutboxRepository outboxRepository;
  private final ObjectMapper objectMapper;

  public JpaTaskWriteRepositoryAdapter(SpringDataTaskRepository repository, JpaOutboxRepository outboxRepository,
      ObjectMapper objectMapper) {
    this.repository = repository;
    this.outboxRepository = outboxRepository;
    this.objectMapper = objectMapper;
  }

  @Override
  @Transactional
  @SuppressWarnings("null")
  public Task save(Task task) {
    if (task == null) {
      throw new IllegalArgumentException("Task cannot be null");
    }
    TaskEntity savedEntity = repository.save(toEntity(task));

    task.getDomainEvents().forEach(event -> {
      Object eventToSave = event;
      if (event instanceof TaskCreatedEvent created && (created.taskId() == null || created.taskId().value() == null)) {
        eventToSave = new TaskCreatedEvent(new TaskId(savedEntity.getId()), created.title(), created.userId());
      }
      saveEvent(String.valueOf(savedEntity.getId()), eventToSave);
    });
    task.clearDomainEvents();

    return toDomain(savedEntity);
  }

  private void saveEvent(String aggregateId, Object event) {
    String type = resolveEventType(event);
    try {
      String payload = objectMapper.writeValueAsString(event);
      outboxRepository.save(new OutboxEntity(aggregateId, type, payload));
    } catch (Exception e) {
      throw new RuntimeException("Failed to serialize event for outbox", e);
    }
  }

  private String resolveEventType(Object event) {
    if (event instanceof TaskCreatedEvent)
      return "TASK_CREATED";
    if (event instanceof TaskUpdatedEvent)
      return "TASK_UPDATED";
    if (event instanceof TaskDeletedEvent)
      return "TASK_DELETED";
    return event.getClass().getSimpleName().toUpperCase();
  }

  @Override
  @Transactional
  @SuppressWarnings("null")
  public void delete(TaskId id) {
    if (id == null || id.value() == null) {
      return;
    }

    repository.findById(id.value()).ifPresent(entity -> {
      repository.delete(entity);
      saveEvent(String.valueOf(entity.getId()), new TaskDeletedEvent(id, new UserId(entity.getUserId())));
    });
  }

  private TaskEntity toEntity(Task task) {
    Long idValue = Optional.ofNullable(task.getId()).map(TaskId::value).orElse(null);
    return new TaskEntity(
        idValue,
        task.getTitle() != null ? task.getTitle().value() : null,
        task.getDescription() != null ? task.getDescription().value() : null,
        task.getStatus().name(),
        task.getPriority().name(),
        task.getProject().name(),
        Optional.ofNullable(task.getUserId()).map(UserId::value).orElse(null),
        task.getCreatedAt(),
        task.getUpdatedAt() != null ? task.getUpdatedAt() : LocalDateTime.now(),
        task.getVersion());
  }

  private Task toDomain(TaskEntity entity) {
    return new Task(
        new TaskId(entity.getId()),
        new com.taskgo.taskservice.domain.model.TaskTitle(entity.getTitle()),
        new com.taskgo.taskservice.domain.model.TaskDescription(entity.getDescription()),
        new UserId(entity.getUserId()),
        TaskStatus.valueOf(entity.getStatus()),
        TaskPriority.valueOf(entity.getPriority()),
        TaskProject.valueOf(entity.getProject()),
        entity.getCreatedAt(),
        entity.getUpdatedAt(),
        entity.getVersion());
  }
}
