package com.taskgo.taskservice.infrastructure.rest.dto;

import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.TaskStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request object for updating an existing task")
public class UpdateTaskRequestDto {
  @Schema(description = "User ID who is updating the task", example = "101")
  @NotNull(message = "User ID is required for audit")
  private Long userId;

  @Schema(description = "New title", example = "Buy groceries")
  @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
  private String title;

  @Schema(description = "New description", example = "Bread, Milk, Butter")
  @Size(max = 500, message = "Description cannot exceed 500 characters")
  private String description;
  @Schema(description = "New priority", example = "HIGH")
  private TaskPriority priority;
  @Schema(description = "New status", example = "COMPLETED")
  private TaskStatus status;
  @Schema(description = "New project", example = "HOME")
  private TaskProject project;

  @Schema(description = "Expected version for optimistic locking", example = "0")
  @NotNull(message = "Version is required for optimistic locking")
  private Long version;

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public String getPriority() {
    return priority != null ? priority.name() : null;
  }

  public String getStatus() {
    return status != null ? status.name() : null;
  }

  public String getProject() {
    return project != null ? project.name() : null;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setPriority(TaskPriority priority) {
    this.priority = priority;
  }

  public void setStatus(TaskStatus status) {
    this.status = status;
  }

  public void setProject(TaskProject project) {
    this.project = project;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public Long getUserId() {
    return userId;
  }
}
