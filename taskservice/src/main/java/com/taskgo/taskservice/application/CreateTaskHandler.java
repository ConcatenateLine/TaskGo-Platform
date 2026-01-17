package com.taskgo.taskservice.application;

import com.taskgo.taskservice.domain.service.CreateTaskUseCase;
import com.taskgo.taskservice.infrastructure.rest.dto.CreateTaskRequestDto;
import com.taskgo.taskservice.infrastructure.rest.mapper.TaskMapper;
import com.taskgo.taskservice.domain.model.command.CreateTaskCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateTaskHandler {
  private final CreateTaskUseCase createTaskUseCase;

  public CreateTaskHandler(CreateTaskUseCase createTaskUseCase) {
    this.createTaskUseCase = createTaskUseCase;
  }

  @Transactional
  public void handle(CreateTaskRequestDto dto) {
    CreateTaskCommand command = TaskMapper.toCommand(dto);
    createTaskUseCase.create(command);
  }
}
