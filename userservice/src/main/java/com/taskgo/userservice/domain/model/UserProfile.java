package com.taskgo.userservice.domain.model;

import java.util.Objects;

public final class UserProfile {
    private final String firstName;
    private final String lastName;
    private final String avatarUrl;
    private final String phoneNumber;
    private final String timezone;
    
    private UserProfile(Builder builder) {
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.avatarUrl = builder.avatarUrl;
        this.phoneNumber = builder.phoneNumber;
        this.timezone = builder.timezone;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public String getAvatarUrl() {
        return avatarUrl;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public String getTimezone() {
        return timezone;
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserProfile that = (UserProfile) o;
        return Objects.equals(firstName, that.firstName) &&
               Objects.equals(lastName, that.lastName) &&
               Objects.equals(avatarUrl, that.avatarUrl) &&
               Objects.equals(phoneNumber, that.phoneNumber) &&
               Objects.equals(timezone, that.timezone);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, avatarUrl, phoneNumber, timezone);
    }
    
    @Override
    public String toString() {
        return "UserProfile{" +
               "firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", avatarUrl='" + avatarUrl + '\'' +
               ", phoneNumber='" + phoneNumber + '\'' +
               ", timezone='" + timezone + '\'' +
               '}';
    }
    
    public static class Builder {
        private String firstName;
        private String lastName;
        private String avatarUrl;
        private String phoneNumber;
        private String timezone = "UTC";
        
        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }
        
        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }
        
        public Builder avatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
            return this;
        }
        
        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }
        
        public Builder timezone(String timezone) {
            this.timezone = timezone;
            return this;
        }
        
        public UserProfile build() {
            if (firstName == null || firstName.trim().isEmpty()) {
                throw new IllegalArgumentException("First name is required");
            }
            if (lastName == null || lastName.trim().isEmpty()) {
                throw new IllegalArgumentException("Last name is required");
            }
            
            return new UserProfile(this);
        }
    }
}