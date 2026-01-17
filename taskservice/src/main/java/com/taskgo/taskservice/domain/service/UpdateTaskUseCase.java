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

  public UpdateTaskUseCase(UserValidationPort userValidation,
      TaskReadRepository reader, TaskWriteRepository writer) {
    this.userValidation = userValidation;
    this.reader = reader;
    this.writer = writer;
  }

  public void update(UpdateTaskCommand command) {
    if (!userValidation.userExists(command.userId())) {
      throw new IllegalArgumentException("User not found");
    }

    Task existing = reader.findById(command.id()).orElseThrow(() -> new TaskNotFoundException(command.id()));

    if (!existing.getVersion().equals(command.version())) {
      throw new ConcurrencyConflictException(command.id());
    }

    existing.updateDetails(command.title(), command.description());
    existing.updateStatus(command.status());
    existing.updatePriority(command.priority());
    existing.updateProject(command.project());

    writer.save(existing);
  }
}
