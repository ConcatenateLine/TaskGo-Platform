package com.taskgo.taskservice.domain.model.command;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.UserId;
import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskStatus;
import com.taskgo.taskservice.domain.model.TaskProject;

public record UpdateTaskCommand(
                TaskId id,
                UserId userId,
                String title,
                String description,
                TaskStatus status,
                TaskPriority priority,
                TaskProject project,
                Long version) {
}
