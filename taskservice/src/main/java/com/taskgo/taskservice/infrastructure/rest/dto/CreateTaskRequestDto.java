package com.taskgo.taskservice.infrastructure.rest.dto;

import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.TaskStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request object for creating a new task")
public class CreateTaskRequestDto {
  @Schema(description = "User ID who owns the task", example = "101")
  @NotNull(message = "User ID is required")
  private Long userId;

  @Schema(description = "Title of the task", example = "Buy groceries")
  @NotBlank(message = "Title is required")
  @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
  private String title;

  @Schema(description = "Detailed description", example = "Milk, Eggs, Bread")
  @Size(max = 500, message = "Description cannot exceed 500 characters")
  private String description;
  @Schema(description = "Initial status", example = "TODO")
  private TaskStatus status;
  @Schema(description = "Task priority", example = "MEDIUM")
  private TaskPriority priority;
  @Schema(description = "Project category", example = "PERSONAL")
  private TaskProject project;
  private Long id; // Ignored for creation but kept for simplicity

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getStatus() {
    return status != null ? status.name() : null;
  }

  public void setStatus(TaskStatus status) {
    this.status = status;
  }

  public String getPriority() {
    return priority != null ? priority.name() : null;
  }

  public void setPriority(TaskPriority priority) {
    this.priority = priority;
  }

  public String getProject() {
    return project != null ? project.name() : null;
  }

  public void setProject(TaskProject project) {
    this.project = project;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

}
