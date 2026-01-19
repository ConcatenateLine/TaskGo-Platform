package com.taskgo.taskservice.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.taskgo.taskservice.domain.event.TaskCreatedEvent;
import com.taskgo.taskservice.domain.event.TaskUpdatedEvent;
import com.taskgo.taskservice.domain.service.TaskStatusTransitionService;

public class Task {
  private final TaskId id;
  private TaskTitle title;
  private TaskDescription description;
  private TaskStatus status;
  private TaskPriority priority;
  private TaskProject project;
  private final UserId userId;
  private final LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private Long version;
  private final List<Object> domainEvents = new ArrayList<>();

  // Factory method for creating new tasks
  public static Task create(TaskId id, TaskTitle title, TaskDescription description, UserId userId,
      TaskProject project, TaskPriority priority) {
    if (userId == null) {
      throw new IllegalArgumentException("Task must belong to a user");
    }

    Task task = new Task(id, title, description, userId, TaskStatus.TODO, priority, project);
    task.recordEvent(new TaskCreatedEvent(id, title.value(), userId));
    return task;
  }

  // Private constructor for creation
  private Task(TaskId id, TaskTitle title, TaskDescription description, UserId userId, TaskStatus status,
      TaskPriority priority, TaskProject project) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.status = status;
    this.priority = priority;
    this.project = project;
    this.userId = userId;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  // Public constructor ONLY for reconstitution (e.g. from DB)
  public Task(TaskId id, TaskTitle title, TaskDescription description, UserId userId, TaskStatus status,
      TaskPriority priority, TaskProject project, LocalDateTime createdAt, LocalDateTime updatedAt, Long version) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.status = status;
    this.priority = priority;
    this.project = project;
    this.userId = userId;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
    this.version = version;
  }

  // Bussiness behavior
  public void changeTitleAndDescription(String title, String description) {
    TaskTitle newTitle = (title != null && !title.isBlank()) ? new TaskTitle(title) : this.title;
    TaskDescription newDescription = description != null ? new TaskDescription(description) : this.description;

    if (!newTitle.equals(this.title) || !newDescription.equals(this.description)) {
      this.title = newTitle;
      this.description = newDescription;
      this.updatedAt = LocalDateTime.now();
      recordEvent(new TaskUpdatedEvent(id, this.title.value(), status.name(), priority.name(), project.name(), userId));
    }
  }

  public void updateStatus(TaskStatus status, TaskStatusTransitionService transitionService) {
    if (status != null && this.status != status) {
      transitionService.validateTransition(this, status);
      this.status = status;
      this.updatedAt = LocalDateTime.now();
      recordEvent(new TaskUpdatedEvent(id, title.value(), status.name(), priority.name(), project.name(), userId));
    }
  }

  public void changePriorityTo(TaskPriority priority) {
    if (priority != null && this.priority != priority) {
      this.priority = priority;
      this.updatedAt = LocalDateTime.now();
      recordEvent(new TaskUpdatedEvent(id, title.value(), status.name(), priority.name(), project.name(), userId));
    }
  }

  public void changeProjectTo(TaskProject project) {
    if (project != null && this.project != project) {
      this.project = project;
      this.updatedAt = LocalDateTime.now();
      recordEvent(new TaskUpdatedEvent(id, title.value(), status.name(), priority.name(), project.name(), userId));
    }
  }

  public void completeTask() {
    if (this.status != TaskStatus.COMPLETED) {
      this.status = TaskStatus.COMPLETED;
      this.updatedAt = LocalDateTime.now();
      recordEvent(new TaskUpdatedEvent(id, title.value(), status.name(), priority.name(), project.name(), userId));
    }
  }

  public void startWorkingOnTask() {
    if (this.status != TaskStatus.IN_PROGRESS) {
      this.status = TaskStatus.IN_PROGRESS;
      this.updatedAt = LocalDateTime.now();
      recordEvent(new TaskUpdatedEvent(id, title.value(), status.name(), priority.name(), project.name(), userId));
    }
  }

  public void resetTaskToTodo() {
    if (this.status != TaskStatus.TODO) {
      this.status = TaskStatus.TODO;
      this.updatedAt = LocalDateTime.now();
      recordEvent(new TaskUpdatedEvent(id, title.value(), status.name(), priority.name(), project.name(), userId));
    }
  }

  public TaskId getId() {
    return id;
  }

  public TaskTitle getTitle() {
    return title;
  }

  public TaskDescription getDescription() {
    return description;
  }

  public TaskStatus getStatus() {
    return status;
  }

  public TaskPriority getPriority() {
    return priority;
  }

  public TaskProject getProject() {
    return project;
  }

  public UserId getUserId() {
    return userId;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public Long getVersion() {
    return version;
  }

  public String toString() {
    return "Task{" +
        "id=" + id +
        ", title='" + title + '\'' +
        ", description='" + description + '\'' +
        ", status='" + status + '\'' +
        ", priority='" + priority + '\'' +
        ", project='" + project + '\'' +
        ", userId=" + userId +
        ", createdAt=" + createdAt +
        ", updatedAt=" + updatedAt +
        '}';
  }

  // Event handling
  private void recordEvent(Object event) {
    this.domainEvents.add(event);
  }

  public List<Object> getDomainEvents() {
    return Collections.unmodifiableList(domainEvents);
  }

  public void clearDomainEvents() {
    this.domainEvents.clear();
  }
}
