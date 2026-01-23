package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.UserAuthenticated;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;

public class AuthenticateUserUseCase {
    private final UserReadRepository userReadRepository;
    
    public AuthenticateUserUseCase(UserReadRepository userReadRepository) {
        this.userReadRepository = userReadRepository;
    }
    
    public UserAuthenticated authenticate(UserId userId, String rawPassword, String clientIp, String userAgent) {
        userReadRepository.findById(userId)
            .orElseThrow(() -> new com.taskgo.userservice.domain.exception.UserNotFoundException("User not found: " + userId.getValue()));
        
        // This method should not be used - authentication must be handled at infrastructure level
        throw new UnsupportedOperationException(
            "Authentication must be handled at infrastructure level using InfrastructureAuthenticationService"
        );
    }
}