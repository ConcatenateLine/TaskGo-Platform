package com.taskgo.taskservice.domain.port.repository;

import com.taskgo.taskservice.domain.model.Task;

import com.taskgo.taskservice.domain.model.TaskId;

public interface TaskWriteRepository {
  Task save(Task task);

  void delete(TaskId id);
}
