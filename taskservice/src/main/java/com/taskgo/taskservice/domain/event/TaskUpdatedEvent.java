package com.taskgo.taskservice.domain.event;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;

public record TaskUpdatedEvent(TaskId taskId, String title, String status, String priority, String project,
        UserId userId) {
}
