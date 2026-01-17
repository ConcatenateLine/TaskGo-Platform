package com.taskgo.taskservice.domain.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.taskgo.taskservice.domain.port.repository.TaskReadRepository;
import com.taskgo.taskservice.infrastructure.rest.dto.TaskResponse;
import com.taskgo.taskservice.infrastructure.rest.dto.ListTasksRequestsDto;
import com.taskgo.taskservice.infrastructure.rest.mapper.TaskMapper;

import com.taskgo.taskservice.domain.model.TaskCriteria;
import com.taskgo.taskservice.domain.model.UserId;

public class TaskFilter {
  private final TaskReadRepository reader;

  public TaskFilter(TaskReadRepository reader) {
    this.reader = reader;
  }

  public Page<TaskResponse> filterAll(ListTasksRequestsDto filter, Pageable pageable) {
    TaskCriteria criteria = new TaskCriteria(
        filter.getUserId() != null ? new UserId(filter.getUserId()) : null,
        filter.getTitle(),
        filter.getDescription(),
        filter.getPriority(),
        filter.getStatus(),
        filter.getProject(),
        filter.getCreatedAt(),
        filter.getUpdatedAt());

    return reader.findByCriteria(criteria, pageable)
        .map(TaskMapper::toTaskResponse);
  }
}
