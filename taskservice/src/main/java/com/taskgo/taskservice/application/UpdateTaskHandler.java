package com.taskgo.taskservice.application;

import com.taskgo.taskservice.domain.service.UpdateTaskUseCase;
import com.taskgo.taskservice.infrastructure.rest.dto.UpdateTaskRequestDto;
import com.taskgo.taskservice.infrastructure.rest.mapper.TaskMapper;
import com.taskgo.taskservice.domain.model.command.UpdateTaskCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateTaskHandler {
  private final UpdateTaskUseCase updateTaskUseCase;

  public UpdateTaskHandler(UpdateTaskUseCase updateTaskUseCase) {
    this.updateTaskUseCase = updateTaskUseCase;
  }

  @Transactional
  public void handle(Long id, Long userId, UpdateTaskRequestDto dto) {
    UpdateTaskCommand command = TaskMapper.toCommand(dto, id, userId);
    updateTaskUseCase.update(command);
  }
}
