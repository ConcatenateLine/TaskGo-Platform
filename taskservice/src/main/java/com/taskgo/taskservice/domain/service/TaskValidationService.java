package com.taskgo.taskservice.domain.service;

import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskTitle;
import com.taskgo.taskservice.domain.model.TaskDescription;
import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;

public class TaskValidationService {

    public void validateTaskCreation(TaskTitle title, TaskDescription description, 
                                 TaskPriority priority, TaskProject project) {
        validateTitle(title);
        validateDescription(description);
        validatePriority(priority);
        validateProject(project);
    }

    public void validateTaskUpdate(TaskTitle title, TaskDescription description) {
        validateTitle(title);
        validateDescription(description);
    }

    private void validateTitle(TaskTitle title) {
        if (title == null || title.value().isBlank()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        
        String titleValue = title.value();
        if (titleValue.length() > 100) {
            throw new IllegalArgumentException("Task title cannot exceed 100 characters");
        }
        
        if (containsProfanity(titleValue)) {
            throw new IllegalArgumentException("Task title contains inappropriate content");
        }
    }

    private void validateDescription(TaskDescription description) {
        if (description != null && description.value().length() > 500) {
            throw new IllegalArgumentException("Task description cannot exceed 500 characters");
        }
    }

    private void validatePriority(TaskPriority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Task priority is required");
        }
    }

    private void validateProject(TaskProject project) {
        if (project == null) {
            throw new IllegalArgumentException("Task project is required");
        }
    }

    private boolean containsProfanity(String text) {
        String[] profanityList = {"spam", "abuse", "inappropriate"};
        String lowerText = text.toLowerCase();
        
        for (String profanity : profanityList) {
            if (lowerText.contains(profanity)) {
                return true;
            }
        }
        return false;
    }

    public boolean canTaskBeDeleted(Task task) {
        return task != null && 
               task.getId() != null && 
               !task.getStatus().name().equals("COMPLETED");
    }

    public void validateTaskDeletion(Task task) {
        if (!canTaskBeDeleted(task)) {
            throw new IllegalStateException("Cannot delete completed tasks");
        }
    }
}
