package com.taskgo.taskservice.domain.event;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;

public class TaskUpdatedEventV1 extends VersionedDomainEvent {
    private final TaskId taskId;
    private final String title;
    private final String status;
    private final String priority;
    private final String project;
    private final UserId userId;

    public TaskUpdatedEventV1(TaskId taskId, String title, String status, String priority, String project, UserId userId) {
        super("TASK_UPDATED_V1", "1.0");
        this.taskId = taskId;
        this.title = title;
        this.status = status;
        this.priority = priority;
        this.project = project;
        this.userId = userId;
    }

    public TaskId getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public String getProject() {
        return project;
    }

    public UserId getUserId() {
        return userId;
    }
}
