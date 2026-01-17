package com.taskgo.taskservice.infrastructure.rest;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskgo.taskservice.application.CreateTaskHandler;
import com.taskgo.taskservice.infrastructure.rest.dto.CreateTaskRequestDto;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Task Command", description = "Operations to create and update tasks")
public class CreateTaskController {
    private final CreateTaskHandler createTaskHandler;

    public CreateTaskController(CreateTaskHandler createTaskHandler) {
        this.createTaskHandler = createTaskHandler;
    }

    @PostMapping
    @Operation(summary = "Create a new task")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void create(@Valid @RequestBody CreateTaskRequestDto dto) {
        createTaskHandler.handle(dto);
    }
}
