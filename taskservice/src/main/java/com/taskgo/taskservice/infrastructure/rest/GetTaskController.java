package com.taskgo.taskservice.infrastructure.rest;

import com.taskgo.taskservice.application.GetTaskHandler;
import com.taskgo.taskservice.infrastructure.rest.dto.TaskResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Task Query", description = "Endpoints for retrieving tasks")
public class GetTaskController {
    private final GetTaskHandler handler;

    public GetTaskController(GetTaskHandler handler) {
        this.handler = handler;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID", description = "Retrieves a single task by its unique identifier")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id) {
        return ResponseEntity.ok(handler.handle(id));
    }
}
