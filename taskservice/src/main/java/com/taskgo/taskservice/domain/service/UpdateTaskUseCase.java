package com.taskgo.taskservice.domain.service;

import com.taskgo.taskservice.domain.model.Task;

import com.taskgo.taskservice.domain.model.command.UpdateTaskCommand;

import com.taskgo.taskservice.domain.port.UserValidationPort;
import com.taskgo.taskservice.domain.port.repository.TaskReadRepository;
import com.taskgo.taskservice.domain.port.repository.TaskWriteRepository;

import com.taskgo.taskservice.domain.exception.TaskNotFoundException;
import com.taskgo.taskservice.domain.exception.ConcurrencyConflictException;

public class UpdateTaskUseCase {
  private final UserValidationPort userValidation;
  private final TaskReadRepository reader;
  private final TaskWriteRepository writer;
  private final TaskStatusTransitionService statusTransitionService;

  public UpdateTaskUseCase(UserValidationPort userValidation,
      TaskReadRepository reader, TaskWriteRepository writer,
      TaskStatusTransitionService statusTransitionService) {
    this.userValidation = userValidation;
    this.reader = reader;
    this.writer = writer;
    this.statusTransitionService = statusTransitionService;
  }

  public void update(UpdateTaskCommand command) {
    if (!userValidation.userExists(command.userId())) {
      throw new IllegalArgumentException("User not found");
    }

    Task existing = reader.findById(command.id()).orElseThrow(() -> new TaskNotFoundException(command.id()));

    if (!existing.getVersion().equals(command.version())) {
      throw new ConcurrencyConflictException(command.id());
    }

    existing.changeTitleAndDescription(command.title(), command.description());
    existing.updateStatus(command.status(), statusTransitionService);
    existing.changePriorityTo(command.priority());
    existing.changeProjectTo(command.project());

    writer.save(existing);
  }
}
