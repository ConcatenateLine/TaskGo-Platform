package com.taskgo.taskservice.domain.model;

public record TaskDescription(String value) {
    public TaskDescription {
        if (value != null && value.length() > 500) {
            throw new IllegalArgumentException("Task description cannot exceed 500 characters");
        }
    }
}
