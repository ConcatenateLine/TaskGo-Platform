package com.taskgo.taskservice.infrastructure.rest.dto;

import java.time.LocalDateTime;

import com.taskgo.taskservice.domain.model.Task;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response object representing a task")
public class TaskResponse {
  @Schema(description = "Unique identifier of the task", example = "1")
  private Long id;
  @Schema(description = "Title of the task", example = "Buy groceries")
  private String title;
  @Schema(description = "Detailed description", example = "Milk, Eggs, Bread")
  private String description;
  @Schema(description = "Task priority", example = "MEDIUM")
  private String priority;
  @Schema(description = "Current status", example = "TODO")
  private String status;
  @Schema(description = "Project category", example = "PERSONAL")
  private String project;
  @Schema(description = "User ID who owns the task", example = "101")
  private Long userId;
  @Schema(description = "Timestamp when the task was created")
  private LocalDateTime createdAt;
  @Schema(description = "Timestamp when the task was last updated")
  private LocalDateTime updatedAt;

  public TaskResponse(Task task) {
    this.id = task.getId().value();
    this.title = task.getTitle().value();
    this.description = task.getDescription() != null ? task.getDescription().value() : null;
    this.priority = task.getPriority().name();
    this.status = task.getStatus().name();
    this.project = task.getProject().name();
    this.userId = task.getUserId().value();
    this.createdAt = task.getCreatedAt();
    this.updatedAt = task.getUpdatedAt();
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public String getPriority() {
    return priority;
  }

  public String getStatus() {
    return status;
  }

  public String getProject() {
    return project;
  }

  public Long getUserId() {
    return userId;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public String toString() {
    return "TaskResponse{" +
        "id=" + id +
        ", title='" + title + '\'' +
        ", description='" + description + '\'' +
        ", priority='" + priority + '\'' +
        ", status='" + status + '\'' +
        ", project='" + project + '\'' +
        ", userId=" + userId +
        ", createdAt=" + createdAt +
        ", updatedAt=" + updatedAt +
        '}';
  }
}
