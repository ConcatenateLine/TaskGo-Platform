package com.taskgo.taskservice.domain.model;

import java.time.LocalDateTime;

public record TaskCriteria(
        UserId userId,
        String title,
        String description,
        TaskPriority priority,
        TaskStatus status,
        TaskProject project,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
