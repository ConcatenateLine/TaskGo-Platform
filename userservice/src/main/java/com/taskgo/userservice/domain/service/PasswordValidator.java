package com.taskgo.userservice.domain.service;

import java.util.regex.Pattern;

public class PasswordValidator {
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");
    
    private final int minLength;
    private final boolean requireUppercase;
    private final boolean requireLowercase;
    private final boolean requireDigits;
    private final boolean requireSpecial;
    
    public PasswordValidator(int minLength, boolean requireUppercase, boolean requireLowercase, 
                          boolean requireDigits, boolean requireSpecial) {
        this.minLength = minLength;
        this.requireUppercase = requireUppercase;
        this.requireLowercase = requireLowercase;
        this.requireDigits = requireDigits;
        this.requireSpecial = requireSpecial;
    }
    
    public void validate(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        if (password.length() < minLength) {
            throw new IllegalArgumentException(
                String.format("Password must be at least %d characters long", minLength)
            );
        }
        
        if (requireUppercase && !UPPERCASE_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Password must contain at least one uppercase letter");
        }
        
        if (requireLowercase && !LOWERCASE_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Password must contain at least one lowercase letter");
        }
        
        if (requireDigits && !DIGIT_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Password must contain at least one digit");
        }
        
        if (requireSpecial && !SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Password must contain at least one special character");
        }
        
        if (containsCommonPatterns(password)) {
            throw new IllegalArgumentException("Password is too common or weak");
        }
    }
    
    private boolean containsCommonPatterns(String password) {
        String lowerPassword = password.toLowerCase();
        
        return lowerPassword.contains("password") ||
               lowerPassword.contains("123456") ||
               lowerPassword.contains("qwerty") ||
               isSequentialPattern(lowerPassword) ||
               isRepeatedPattern(lowerPassword);
    }
    
    private boolean isSequentialPattern(String password) {
        if (password.length() < 3) return false;
        
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);
            
            if ((c2 == c1 + 1 && c3 == c2 + 1) ||
                (c2 == c1 - 1 && c3 == c2 - 1)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isRepeatedPattern(String password) {
        if (password.length() < 3) return false;
        
        char firstChar = password.charAt(0);
        for (int i = 1; i < password.length(); i++) {
            if (password.charAt(i) != firstChar) {
                return false;
            }
        }
        return password.length() >= 3;
    }
}