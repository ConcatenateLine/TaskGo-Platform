package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.command.CreateUserCommand;
import com.taskgo.userservice.domain.exception.EmailAlreadyExistsException;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;

public class CreateUserUseCase {
    private final UserWriteRepository userWriteRepository;
    
    public CreateUserUseCase(UserWriteRepository userWriteRepository) {
        this.userWriteRepository = userWriteRepository;
    }
    
    public User create(CreateUserCommand command) {
        if (userWriteRepository.existsByEmail(command.email())) {
            throw new EmailAlreadyExistsException("Email already registered: " + command.email().getValue());
        }
        
        User user = User.create(command);
        userWriteRepository.save(user);
        
        return user;
    }
}