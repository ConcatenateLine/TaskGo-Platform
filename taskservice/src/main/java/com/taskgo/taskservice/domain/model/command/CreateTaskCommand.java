package com.taskgo.taskservice.domain.model.command;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;
import com.taskgo.taskservice.domain.model.TaskProject;

import com.taskgo.taskservice.domain.model.TaskPriority;

public record CreateTaskCommand(
        TaskId id,
        UserId userId,
        String title,
        String description,
        TaskPriority priority,
        TaskProject project) {
}
