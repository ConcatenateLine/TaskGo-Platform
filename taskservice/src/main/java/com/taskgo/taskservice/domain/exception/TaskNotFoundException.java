package com.taskgo.taskservice.domain.exception;

import com.taskgo.taskservice.domain.model.TaskId;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(TaskId id) {
        super("Task not found with id: " + id.value());
    }

    public TaskNotFoundException(String message) {
        super(message);
    }
}
