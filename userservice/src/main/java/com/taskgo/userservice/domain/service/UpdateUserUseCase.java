package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.command.UpdateUserCommand;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import com.taskgo.userservice.domain.exception.UserNotFoundException;

public class UpdateUserUseCase {
    private final UserReadRepository userReadRepository;
    private final UserWriteRepository userWriteRepository;
    
    public UpdateUserUseCase(UserReadRepository userReadRepository, 
                            UserWriteRepository userWriteRepository) {
        this.userReadRepository = userReadRepository;
        this.userWriteRepository = userWriteRepository;
    }
    
    public User updateProfile(UserId userId, UpdateUserCommand command) {
        User user = userReadRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found: " + userId.getValue()));
        
        user.updateProfile(command);
        userWriteRepository.save(user);
        
        return user;
    }
}