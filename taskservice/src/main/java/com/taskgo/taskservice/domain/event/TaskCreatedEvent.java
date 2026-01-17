package com.taskgo.taskservice.domain.event;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;

public record TaskCreatedEvent(TaskId taskId, String title, UserId userId) {
}
