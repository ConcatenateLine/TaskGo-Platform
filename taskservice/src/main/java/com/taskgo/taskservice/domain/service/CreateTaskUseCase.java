package com.taskgo.taskservice.domain.service;

import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskTitle;
import com.taskgo.taskservice.domain.model.TaskDescription;

import com.taskgo.taskservice.domain.model.command.CreateTaskCommand;

import com.taskgo.taskservice.domain.port.UserValidationPort;
import com.taskgo.taskservice.domain.port.repository.TaskWriteRepository;

public class CreateTaskUseCase {
  private final UserValidationPort userValidation;
  private final TaskWriteRepository taskWriter;

  public CreateTaskUseCase(UserValidationPort userValidation, TaskWriteRepository taskWriter) {
    this.userValidation = userValidation;
    this.taskWriter = taskWriter;
  }

  public void create(CreateTaskCommand command) {
    if (!userValidation.userExists(command.userId())) {
      throw new IllegalArgumentException("User not found");
    }

    Task task = Task.create(command.id(), new TaskTitle(command.title()),
        new TaskDescription(command.description()), command.userId(),
        command.project(),
        command.priority());

    taskWriter.save(task);
  }
}
