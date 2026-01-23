package com.taskgo.userservice.infrastructure.security.service;

import com.taskgo.userservice.domain.model.EncryptedPassword;
import org.springframework.stereotype.Service;

@Service
public class PasswordVerificationService {
    
    private final PasswordEncoder passwordEncoder;
    
    public PasswordVerificationService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    public boolean verifyPassword(EncryptedPassword encryptedPassword, String rawPassword) {
        if (encryptedPassword == null || rawPassword == null) {
            return false;
        }
        
        // Use BCrypt to verify the password
        return passwordEncoder.matches(rawPassword, encryptedPassword.getValue());
    }
}
