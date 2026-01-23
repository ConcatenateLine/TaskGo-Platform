package com.taskgo.userservice.domain.model;

import java.util.Objects;

public final class EncryptedPassword {
    private final String value;
    
    private EncryptedPassword(String value) {
        this.value = value;
    }

    public static EncryptedPassword of(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        return new EncryptedPassword(value);
    }
    
    public static EncryptedPassword fromHash(String hashedPassword) {
        if (hashedPassword == null || hashedPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Hashed password cannot be null or empty");
        }
        return new EncryptedPassword(hashedPassword);
    }
    
    public String getValue() { 
        return value; 
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EncryptedPassword that = (EncryptedPassword) o;
        return Objects.equals(value, that.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return "******";
    }
}