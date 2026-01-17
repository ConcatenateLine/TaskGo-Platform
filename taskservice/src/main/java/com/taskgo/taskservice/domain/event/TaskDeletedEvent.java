package com.taskgo.taskservice.domain.event;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;

public record TaskDeletedEvent(TaskId taskId, UserId userId) {
}
