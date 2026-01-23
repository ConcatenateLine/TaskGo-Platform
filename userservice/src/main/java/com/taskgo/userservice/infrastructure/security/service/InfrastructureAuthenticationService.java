package com.taskgo.userservice.infrastructure.security.service;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserAuthenticated;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.domain.exception.InvalidCredentialsException;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class InfrastructureAuthenticationService {
    
    private static final Logger logger = LoggerFactory.getLogger(InfrastructureAuthenticationService.class);
    
    private final UserReadRepository userReadRepository;
    private final PasswordVerificationService passwordVerificationService;
    
    public InfrastructureAuthenticationService(UserReadRepository userReadRepository, 
                             PasswordVerificationService passwordVerificationService) {
        this.userReadRepository = userReadRepository;
        this.passwordVerificationService = passwordVerificationService;
    }
    
    public UserAuthenticated authenticate(String email, String rawPassword, String clientIp, String userAgent) {
        
        User user = userReadRepository.findByEmail(com.taskgo.userservice.domain.model.Email.of(email))
            .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        
        // Verify password using BCrypt at infrastructure level
        boolean passwordMatches = passwordVerificationService.verifyPassword(user.getPassword(), rawPassword);
        
        if (!passwordMatches) {
            logger.warn("Password verification failed for user: {}", email);
            throw new InvalidCredentialsException("Invalid credentials");
        }
        
        // Check if user is active
        if (user.getStatus() != com.taskgo.userservice.domain.model.UserStatus.ACTIVE) {
            throw new com.taskgo.userservice.domain.exception.UserSuspendedException("User account is not active");
        }
        
        logger.info("Authentication successful for user: {}", email);
        
        // Create authenticated user object
        return new UserAuthenticated(user.getId(), user.getEmail(), user.getRoles());
    }
}
