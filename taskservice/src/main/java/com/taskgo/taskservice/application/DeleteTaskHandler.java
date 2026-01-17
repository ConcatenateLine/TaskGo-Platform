package com.taskgo.taskservice.application;

import com.taskgo.taskservice.domain.service.DeleteTaskUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteTaskHandler {
    private final DeleteTaskUseCase deleteTaskUseCase;

    public DeleteTaskHandler(DeleteTaskUseCase deleteTaskUseCase) {
        this.deleteTaskUseCase = deleteTaskUseCase;
    }

    @Transactional
    public void handle(Long id) {
        deleteTaskUseCase.execute(id);
    }
}
