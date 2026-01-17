package com.taskgo.taskservice.domain.port.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.TaskCriteria;

public interface TaskReadRepository {
  Optional<Task> findById(TaskId id);

  Page<Task> findByCriteria(TaskCriteria criteria, Pageable pageable);
}
