package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.service.DeleteUserUseCase;
import com.taskgo.userservice.domain.model.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteUserHandler {
    private final DeleteUserUseCase deleteUserUseCase;
    
    public DeleteUserHandler(DeleteUserUseCase deleteUserUseCase) {
        this.deleteUserUseCase = deleteUserUseCase;
    }
    
    @Transactional
    public void handle(UserId userId) {
        deleteUserUseCase.delete(userId);
    }
}