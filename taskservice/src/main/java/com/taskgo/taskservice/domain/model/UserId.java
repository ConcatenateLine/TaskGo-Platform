package com.taskgo.taskservice.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public record UserId(@JsonValue Long value) {
    @JsonCreator
    public static UserId of(Long value) {
        return new UserId(value);
    }

    public UserId {
        if (value == null) {
            throw new IllegalArgumentException("UserId value cannot be null");
        }
    }
}
