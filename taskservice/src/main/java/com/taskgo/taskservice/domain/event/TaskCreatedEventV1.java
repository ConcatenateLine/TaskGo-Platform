package com.taskgo.taskservice.domain.event;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;

public class TaskCreatedEventV1 extends VersionedDomainEvent {
    private final TaskId taskId;
    private final String title;
    private final UserId userId;

    public TaskCreatedEventV1(TaskId taskId, String title, UserId userId) {
        super("TASK_CREATED_V1", "1.0");
        this.taskId = taskId;
        this.title = title;
        this.userId = userId;
    }

    public TaskId getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public UserId getUserId() {
        return userId;
    }
}
