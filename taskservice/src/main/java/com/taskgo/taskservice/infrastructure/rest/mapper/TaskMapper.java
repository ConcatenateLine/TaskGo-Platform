package com.taskgo.taskservice.infrastructure.rest.mapper;

import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;
import com.taskgo.taskservice.domain.model.TaskStatus;
import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.command.CreateTaskCommand;
import com.taskgo.taskservice.domain.model.command.UpdateTaskCommand;
import com.taskgo.taskservice.infrastructure.rest.dto.CreateTaskRequestDto;
import com.taskgo.taskservice.infrastructure.rest.dto.TaskResponse;
import com.taskgo.taskservice.infrastructure.rest.dto.UpdateTaskRequestDto;

public class TaskMapper {
  public static TaskResponse toTaskResponse(Task task) {
    TaskResponse taskResponse = new TaskResponse(task);
    return taskResponse;
  }

  public static UpdateTaskCommand toCommand(
      UpdateTaskRequestDto dto, Long id, Long userId) {
    return new UpdateTaskCommand(
        new TaskId(id),
        new UserId(userId),
        dto.getTitle(),
        dto.getDescription(),
        dto.getStatus() != null ? TaskStatus.valueOf(dto.getStatus()) : null,
        dto.getPriority() != null ? TaskPriority.valueOf(dto.getPriority()) : null,
        dto.getProject() != null ? TaskProject.valueOf(dto.getProject()) : null,
        dto.getVersion());
  }

  public static CreateTaskCommand toCommand(
      CreateTaskRequestDto dto) {
    return new CreateTaskCommand(
        new TaskId(dto.getId()),
        new UserId(dto.getUserId()),
        dto.getTitle(),
        dto.getDescription(),
        dto.getPriority() != null ? TaskPriority.valueOf(dto.getPriority()) : null,
        dto.getProject() != null ? TaskProject.valueOf(dto.getProject()) : null);
  }
}
