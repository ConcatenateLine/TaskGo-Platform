package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.exception.UserNotFoundException;

import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import com.taskgo.userservice.infrastructure.security.service.PasswordEncoder;

public class ChangePasswordUseCase {
    private final UserReadRepository userReadRepository;
    private final UserWriteRepository userWriteRepository;
    private final PasswordValidator passwordValidator;
    private final PasswordEncoder passwordEncoder;
    
    public ChangePasswordUseCase(UserReadRepository userReadRepository,
                                 UserWriteRepository userWriteRepository,
                                 PasswordValidator passwordValidator,
                                 PasswordEncoder passwordEncoder) {
        this.userReadRepository = userReadRepository;
        this.userWriteRepository = userWriteRepository;
        this.passwordValidator = passwordValidator;
        this.passwordEncoder = passwordEncoder;
    }
    
    public void changePassword(UserId userId, String newPassword) {
        var user = userReadRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId.getValue()));

        passwordValidator.validate(newPassword);
        
        user.changePassword(newPassword, passwordEncoder, true);
        userWriteRepository.save(user);
    }
}