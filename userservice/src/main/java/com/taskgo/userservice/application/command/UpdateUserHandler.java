package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.service.UpdateUserUseCase;
import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.command.UpdateUserCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateUserHandler {
    private final UpdateUserUseCase updateUserUseCase;
    
    public UpdateUserHandler(UpdateUserUseCase updateUserUseCase) {
        this.updateUserUseCase = updateUserUseCase;
    }
    
    @Transactional
    public User handle(UserId userId, UpdateUserCommand command) {
        return updateUserUseCase.updateProfile(userId, command);
    }
}