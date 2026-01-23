package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.model.UserAuthenticated;
import com.taskgo.userservice.infrastructure.security.service.InfrastructureAuthenticationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticateUserHandler {
    private final InfrastructureAuthenticationService infrastructureAuthenticationService;
    
    public AuthenticateUserHandler(InfrastructureAuthenticationService infrastructureAuthenticationService) {
        this.infrastructureAuthenticationService = infrastructureAuthenticationService;
    }
    
    @Transactional
    public UserAuthenticated handle(String email, String password, String clientIp, String userAgent) {
        return infrastructureAuthenticationService.authenticate(email, password, clientIp, userAgent);
    }
}