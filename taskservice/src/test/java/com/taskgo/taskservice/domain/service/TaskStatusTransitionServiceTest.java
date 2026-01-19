package com.taskgo.taskservice.domain.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.taskgo.taskservice.domain.model.Task;
import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.model.TaskTitle;
import com.taskgo.taskservice.domain.model.TaskDescription;
import com.taskgo.taskservice.domain.model.TaskStatus;
import com.taskgo.taskservice.domain.model.TaskPriority;
import com.taskgo.taskservice.domain.model.TaskProject;
import com.taskgo.taskservice.domain.model.UserId;

class TaskStatusTransitionServiceTest {

    private final TaskStatusTransitionService service = new TaskStatusTransitionService();

    @Test
    void shouldAllowTransitionFromTodoToInProgress() {
        Task task = createTaskWithStatus(TaskStatus.TODO);
        
        assertTrue(service.canTransitionTo(task, TaskStatus.IN_PROGRESS));
    }

    @Test
    void shouldAllowTransitionFromTodoToCompleted() {
        Task task = createTaskWithStatus(TaskStatus.TODO);
        
        assertTrue(service.canTransitionTo(task, TaskStatus.COMPLETED));
    }

    @Test
    void shouldAllowTransitionFromInProgressToCompleted() {
        Task task = createTaskWithStatus(TaskStatus.IN_PROGRESS);
        
        assertTrue(service.canTransitionTo(task, TaskStatus.COMPLETED));
    }

    @Test
    void shouldAllowTransitionFromCompletedToTodo() {
        Task task = createTaskWithStatus(TaskStatus.COMPLETED);
        
        assertTrue(service.canTransitionTo(task, TaskStatus.TODO));
    }

    @Test
    void shouldThrowExceptionForInvalidTransition() {
        Task task = createTaskWithStatus(TaskStatus.COMPLETED);
        
        assertFalse(service.canTransitionTo(task, TaskStatus.IN_PROGRESS));
    }

    @Test
    void shouldValidateTransitionSuccessfully() {
        Task task = createTaskWithStatus(TaskStatus.TODO);
        
        assertDoesNotThrow(() -> service.validateTransition(task, TaskStatus.IN_PROGRESS));
    }

    @Test
    void shouldThrowExceptionForInvalidTransitionValidation() {
        Task task = createTaskWithStatus(TaskStatus.COMPLETED);
        
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> service.validateTransition(task, TaskStatus.IN_PROGRESS)
        );
        
        assertTrue(exception.getMessage().contains("Cannot transition task"));
    }

    private Task createTaskWithStatus(TaskStatus status) {
        Task task = Task.create(
            new TaskId(1L),
            new TaskTitle("Test Task"),
            new TaskDescription("Test Description"),
            new UserId(1L),
            TaskProject.PERSONAL,
            TaskPriority.MEDIUM
        );
        
        // Update the task to the desired status for testing
        TaskStatusTransitionService tempService = new TaskStatusTransitionService();
        if (status != TaskStatus.TODO) {
            task.updateStatus(status, tempService);
        }
        
        return task;
    }
}
