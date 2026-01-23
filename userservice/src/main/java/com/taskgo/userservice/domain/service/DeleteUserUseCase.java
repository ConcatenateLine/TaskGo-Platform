package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;

public class DeleteUserUseCase {
    private final UserReadRepository userReadRepository;
    private final UserWriteRepository userWriteRepository;
    
    public DeleteUserUseCase(UserReadRepository userReadRepository,
                             UserWriteRepository userWriteRepository) {
        this.userReadRepository = userReadRepository;
        this.userWriteRepository = userWriteRepository;
    }
    
    public void delete(UserId userId) {
        var user = userReadRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId.getValue()));
        
        user.delete("User requested deletion");
        userWriteRepository.save(user);
    }
}