package com.taskgo.taskservice.application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.taskgo.taskservice.domain.service.TaskFilter;
import com.taskgo.taskservice.infrastructure.rest.dto.TaskResponse;
import com.taskgo.taskservice.infrastructure.rest.dto.ListTasksRequestsDto;

import org.springframework.stereotype.Service;

@Service
public class FilterTasksHandler {
  private final TaskFilter taskFilter;

  public FilterTasksHandler(TaskFilter taskFilter) {
    this.taskFilter = taskFilter;
  }

  public Page<TaskResponse> handle(ListTasksRequestsDto filter, Pageable pageable) {
    return taskFilter.filterAll(filter, pageable);
  }
}
