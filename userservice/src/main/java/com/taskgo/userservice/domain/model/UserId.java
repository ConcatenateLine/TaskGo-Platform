package com.taskgo.userservice.domain.model;

import java.util.UUID;
import org.springframework.lang.NonNull;

public final class UserId {
    private final @NonNull UUID value;
    
    private UserId(@NonNull UUID value) {
        this.value = value;
    }
    
    @SuppressWarnings("null")
    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }
    
    @SuppressWarnings("null")
    public static UserId of(String value) {
        return new UserId(UUID.fromString(value));
    }
    
    public static UserId of(@NonNull UUID value) {
        return new UserId(value);
    }
    
    @NonNull
    public UUID getValue() { 
        return value; 
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserId userId = (UserId) o;
        return value.equals(userId.value);
    }
    
    @Override
    public int hashCode() {
        return value.hashCode();
    }
    
    @Override
    public String toString() {
        return value.toString();
    }
}