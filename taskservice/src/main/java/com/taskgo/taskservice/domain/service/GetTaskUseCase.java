package com.taskgo.taskservice.domain.service;

import com.taskgo.taskservice.domain.exception.TaskNotFoundException;
import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.port.repository.TaskReadRepository;

public class GetTaskUseCase {
    private final TaskReadRepository taskReader;

    public GetTaskUseCase(TaskReadRepository taskReader) {
        this.taskReader = taskReader;
    }

    public Task execute(TaskId id) {
        return taskReader.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id.value()));
    }
}
