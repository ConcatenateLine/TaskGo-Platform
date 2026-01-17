package com.taskgo.taskservice.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public record TaskId(@JsonValue Long value) {
    @JsonCreator
    public static TaskId of(Long value) {
        return new TaskId(value);
    }
}
