package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import com.taskgo.userservice.domain.service.PasswordValidator;
import org.springframework.stereotype.Service;

@Service
public class CreateAdminUserHandler {
    private final UserWriteRepository userWriteRepository;
    private final PasswordValidator passwordValidator;

    public CreateAdminUserHandler(UserWriteRepository userWriteRepository, PasswordValidator passwordValidator) {
        this.userWriteRepository = userWriteRepository;
        this.passwordValidator = passwordValidator;
    }

    public User handle(CreateAdminUserCommand command) {
        User user = User.createAdmin(command, passwordValidator);
        userWriteRepository.save(user);
        return user;
    }
}
