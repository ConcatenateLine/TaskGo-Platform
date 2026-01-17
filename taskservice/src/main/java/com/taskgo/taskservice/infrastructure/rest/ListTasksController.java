package com.taskgo.taskservice.infrastructure.rest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskgo.taskservice.application.FilterTasksHandler;
import com.taskgo.taskservice.infrastructure.rest.dto.TaskResponse;
import com.taskgo.taskservice.infrastructure.rest.dto.ListTasksRequestsDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Task Query")
public class ListTasksController {
  private final FilterTasksHandler handler;

  public ListTasksController(FilterTasksHandler handler) {
    this.handler = handler;
  }

  @GetMapping
  @Operation(summary = "List tasks", description = "Retrieves a list of tasks based on filtering criteria")
  public ResponseEntity<Page<TaskResponse>> listTasks(ListTasksRequestsDto request, Pageable pageable) {
    Page<TaskResponse> responses = handler.handle(request, pageable);
    return ResponseEntity.ok(responses);
  }
}
