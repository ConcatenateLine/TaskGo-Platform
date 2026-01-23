package com.taskgo.userservice.domain.model;

import java.util.Objects;

public final class UserStatus {
    public static final UserStatus ACTIVE = new UserStatus("ACTIVE");
    public static final UserStatus SUSPENDED = new UserStatus("SUSPENDED");
    public static final UserStatus DELETED = new UserStatus("DELETED");
    
    private final String value;
    
    private UserStatus(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    public boolean isSuspended() {
        return this == SUSPENDED;
    }
    
    public boolean isDeleted() {
        return this == DELETED;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserStatus that = (UserStatus) o;
        return value.equals(that.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return value;
    }
    
    public static UserStatus fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("User status cannot be null");
        }
        
        switch (value.toUpperCase()) {
            case "ACTIVE":
                return ACTIVE;
            case "SUSPENDED":
                return SUSPENDED;
            case "DELETED":
                return DELETED;
            default:
                throw new IllegalArgumentException("Unknown user status: " + value);
        }
    }
}