package com.taskgo.taskservice.domain.service;

import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskStatus;

public class TaskStatusTransitionService {

    public boolean canTransitionTo(Task currentTask, TaskStatus newStatus) {
        TaskStatus currentStatus = currentTask.getStatus();
        
        return switch (currentStatus) {
            case TODO -> canTransitionFromTodo(newStatus);
            case IN_PROGRESS -> canTransitionFromInProgress(newStatus);
            case COMPLETED -> canTransitionFromCompleted(newStatus);
        };
    }

    public void validateTransition(Task currentTask, TaskStatus newStatus) {
        if (!canTransitionTo(currentTask, newStatus)) {
            throw new IllegalStateException(
                String.format("Cannot transition task from %s to %s", 
                    currentTask.getStatus(), newStatus)
            );
        }
    }

    private boolean canTransitionFromTodo(TaskStatus newStatus) {
        return newStatus == TaskStatus.IN_PROGRESS || 
               newStatus == TaskStatus.COMPLETED || 
               newStatus == TaskStatus.TODO;
    }

    private boolean canTransitionFromInProgress(TaskStatus newStatus) {
        return newStatus == TaskStatus.COMPLETED || 
               newStatus == TaskStatus.TODO || 
               newStatus == TaskStatus.IN_PROGRESS;
    }

    private boolean canTransitionFromCompleted(TaskStatus newStatus) {
        return newStatus == TaskStatus.TODO || 
               newStatus == TaskStatus.COMPLETED;
    }
}
