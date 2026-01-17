package com.taskgo.taskservice.domain.service;

import com.taskgo.taskservice.domain.model.TaskId;
import com.taskgo.taskservice.domain.port.repository.TaskReadRepository;
import com.taskgo.taskservice.domain.port.repository.TaskWriteRepository;
import com.taskgo.taskservice.domain.exception.TaskNotFoundException;

public class DeleteTaskUseCase {
    private final TaskReadRepository readRepository;
    private final TaskWriteRepository writeRepository;

    public DeleteTaskUseCase(TaskReadRepository readRepository, TaskWriteRepository writeRepository) {
        this.readRepository = readRepository;
        this.writeRepository = writeRepository;
    }

    public void execute(Long id) {
        TaskId taskId = new TaskId(id);
        if (!readRepository.findById(taskId).isPresent()) {
            throw new TaskNotFoundException(taskId);
        }
        writeRepository.delete(taskId);
    }
}
