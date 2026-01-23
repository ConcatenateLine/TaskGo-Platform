package com.taskgo.userservice.application.query;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;

import org.springframework.stereotype.Service;

@Service
public class GetUserHandler {
    private final UserReadRepository userReadRepository;
    
    public GetUserHandler(UserReadRepository userReadRepository) {
        this.userReadRepository = userReadRepository;
    }
    
    public User handle(UserId userId) {
        return userReadRepository.findById(userId)
            .orElseThrow(() -> new com.taskgo.userservice.domain.exception.UserNotFoundException("User not found: " + userId.getValue()));
    }
}