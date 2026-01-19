package com.taskgo.taskservice.infrastructure.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfiguration {

    @Bean
    public com.taskgo.taskservice.domain.service.TaskStatusTransitionService taskStatusTransitionService() {
        return new com.taskgo.taskservice.domain.service.TaskStatusTransitionService();
    }

    @Bean
    public com.taskgo.taskservice.domain.service.CreateTaskUseCase createTaskUseCase(
            com.taskgo.taskservice.domain.port.UserValidationPort userValidation,
            com.taskgo.taskservice.domain.port.repository.TaskWriteRepository taskWriter) {
        return new com.taskgo.taskservice.domain.service.CreateTaskUseCase(userValidation, taskWriter);
    }

    @Bean
    public com.taskgo.taskservice.domain.service.UpdateTaskUseCase updateTaskUseCase(
            com.taskgo.taskservice.domain.port.UserValidationPort userValidation,
            com.taskgo.taskservice.domain.port.repository.TaskReadRepository taskReader,
            com.taskgo.taskservice.domain.port.repository.TaskWriteRepository taskWriter,
            com.taskgo.taskservice.domain.service.TaskStatusTransitionService statusTransitionService) {
        return new com.taskgo.taskservice.domain.service.UpdateTaskUseCase(userValidation, taskReader,
                taskWriter, statusTransitionService);
    }

    @Bean
    public com.taskgo.taskservice.domain.service.GetTaskUseCase getTaskUseCase(
            com.taskgo.taskservice.domain.port.repository.TaskReadRepository taskReader) {
        return new com.taskgo.taskservice.domain.service.GetTaskUseCase(taskReader);
    }

    @Bean
    public com.taskgo.taskservice.domain.service.TaskFilter taskFilter(
            com.taskgo.taskservice.domain.port.repository.TaskReadRepository taskReader) {
        return new com.taskgo.taskservice.domain.service.TaskFilter(taskReader);
    }

    @Bean
    public com.taskgo.taskservice.domain.service.DeleteTaskUseCase deleteTaskUseCase(
            com.taskgo.taskservice.domain.port.repository.TaskReadRepository taskReader,
            com.taskgo.taskservice.domain.port.repository.TaskWriteRepository taskWriter) {
        return new com.taskgo.taskservice.domain.service.DeleteTaskUseCase(taskReader, taskWriter);
    }
}
