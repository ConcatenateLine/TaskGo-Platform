package com.taskgo.userservice.infrastructure.security.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    
    private final AuthenticationManager authenticationManager;
    private final AuthenticationService authenticationService;
    
    public LoginService(AuthenticationManager authenticationManager, 
                      AuthenticationService authenticationService) {
        this.authenticationManager = authenticationManager;
        this.authenticationService = authenticationService;
    }
    
    public String authenticate(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, password)
        );
        
        return authenticationService.generateToken(authentication);
    }
}
