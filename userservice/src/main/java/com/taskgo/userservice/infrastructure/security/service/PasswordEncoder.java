package com.taskgo.userservice.infrastructure.security.service;

public class PasswordEncoder {
    
    private final org.springframework.security.crypto.password.PasswordEncoder delegate;
    
    public PasswordEncoder(org.springframework.security.crypto.password.PasswordEncoder delegate) {
        this.delegate = delegate;
    }
    
    public String encode(String rawPassword) {
        return delegate.encode(rawPassword);
    }
    
    public boolean matches(String rawPassword, String encodedPassword) {
        return delegate.matches(rawPassword, encodedPassword);
    }
}