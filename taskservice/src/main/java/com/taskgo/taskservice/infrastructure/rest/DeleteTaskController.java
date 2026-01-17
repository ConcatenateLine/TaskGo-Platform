package com.taskgo.taskservice.infrastructure.rest;

import com.taskgo.taskservice.application.DeleteTaskHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Task Command")
public class DeleteTaskController {
    private final DeleteTaskHandler handler;

    public DeleteTaskController(DeleteTaskHandler handler) {
        this.handler = handler;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete task", description = "Performs a soft delete on a task by its unique identifier")
    public void deleteTask(@PathVariable Long id) {
        handler.handle(id);
    }
}
