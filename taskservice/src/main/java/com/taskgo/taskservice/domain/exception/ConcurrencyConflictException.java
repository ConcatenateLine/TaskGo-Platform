package com.taskgo.taskservice.domain.exception;

import com.taskgo.taskservice.domain.model.TaskId;

public class ConcurrencyConflictException extends RuntimeException {
    public ConcurrencyConflictException(TaskId id) {
        super("Task with id " + id.value() + " was modified by another process. Please refresh and try again.");
    }
}
