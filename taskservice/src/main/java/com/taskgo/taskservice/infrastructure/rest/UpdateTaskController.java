package com.taskgo.taskservice.infrastructure.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskgo.taskservice.application.UpdateTaskHandler;
import com.taskgo.taskservice.infrastructure.rest.dto.UpdateTaskRequestDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Task Command")
public class UpdateTaskController {
  private final UpdateTaskHandler handler;

  public UpdateTaskController(UpdateTaskHandler handler) {
    this.handler = handler;
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update task", description = "Updates an existing task's details")
  public ResponseEntity<Void> updateTask(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequestDto request) {
    handler.handle(id, request.getUserId(), request);
    return ResponseEntity.noContent().build();
  }
}
