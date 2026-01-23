package com.taskgo.userservice.domain.model;

import java.util.regex.Pattern;
import java.util.Objects;

public final class Email {
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{1,})$");
    
    private final String value;
    
    private Email(String value) {
        this.value = value.toLowerCase().trim();
    }
    
    public static Email of(String value) {
        validate(value);
        return new Email(value);
    }
    
    private static void validate(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        String trimmedEmail = email.trim();
        
        // Additional validation for consecutive dots and invalid dot positions
        if (trimmedEmail.contains("..") || 
            trimmedEmail.contains(".@") || 
            trimmedEmail.contains("@.") ||
            trimmedEmail.startsWith(".") ||
            trimmedEmail.endsWith(".")) {
            throw new IllegalArgumentException("Invalid email format: " + trimmedEmail);
        }
        
        if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + trimmedEmail);
        }
    }
    
    public String getValue() { 
        return value; 
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Email email = (Email) o;
        return Objects.equals(value, email.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
}