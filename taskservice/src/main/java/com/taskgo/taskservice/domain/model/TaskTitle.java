package com.taskgo.taskservice.domain.model;

public record TaskTitle(String value) {
    public TaskTitle {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("Task title cannot exceed 100 characters");
        }
    }
}
