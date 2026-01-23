package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.service.ChangePasswordUseCase;
import com.taskgo.userservice.domain.model.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangePasswordHandler {
    private final ChangePasswordUseCase changePasswordUseCase;
    
    public ChangePasswordHandler(ChangePasswordUseCase changePasswordUseCase) {
        this.changePasswordUseCase = changePasswordUseCase;
    }
    
    @Transactional
    public void handle(UserId userId, String newPassword) {
        changePasswordUseCase.changePassword(userId, newPassword);
    }
}