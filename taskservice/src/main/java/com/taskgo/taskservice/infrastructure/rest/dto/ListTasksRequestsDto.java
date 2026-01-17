package com.taskgo.taskservice.infrastructure.rest.dto;

import java.time.LocalDateTime;

import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.TaskStatus;

public class ListTasksRequestsDto {
  private Long userId;
  private String title;
  private String description;
  private TaskPriority priority;
  private TaskStatus status;
  private TaskProject project;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public ListTasksRequestsDto() {
  }

  public ListTasksRequestsDto(Long userId, String title, String description, TaskPriority priority, TaskStatus status,
      TaskProject project, LocalDateTime createdAt, LocalDateTime updatedAt) {
    this.userId = userId;
    this.title = title;
    this.description = description;
    this.priority = priority;
    this.status = status;
    this.project = project;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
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

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }

  public Long getUserId() {
    return userId;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public TaskPriority getPriority() {
    return priority;
  }

  public TaskStatus getStatus() {
    return status;
  }

  public TaskProject getProject() {
    return project;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public String toString() {
    return "TasksRequestsDto{" +
        "userId=" + userId +
        ", title='" + title + '\'' +
        ", description='" + description + '\'' +
        ", priority=" + priority +
        ", status=" + status +
        ", project=" + project +
        ", createdAt=" + createdAt +
        ", updatedAt=" + updatedAt +
        '}';
  }
}
