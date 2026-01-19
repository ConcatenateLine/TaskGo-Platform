package com.taskgo.taskservice.domain.event;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;

public class TaskDeletedEventV1 extends VersionedDomainEvent {
    private final TaskId taskId;
    private final UserId userId;

    public TaskDeletedEventV1(TaskId taskId, UserId userId) {
        super("TASK_DELETED_V1", "1.0");
        this.taskId = taskId;
        this.userId = userId;
    }

    public TaskId getTaskId() {
        return taskId;
    }

    public UserId getUserId() {
        return userId;
    }
}
