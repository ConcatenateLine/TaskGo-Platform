package com.taskgo.userservice.infrastructure.rest.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateAdminUserRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    String password,
    
    @Size(max = 100, message = "First name must not exceed 100 characters")
    String firstName,
    
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    String lastName,
    
    @Size(max = 500, message = "Avatar URL must not exceed 500 characters")
    String avatarUrl,
    
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    String phoneNumber,
    
    @Size(max = 50, message = "Timezone must not exceed 50 characters")
    String timezone,
    
    @NotEmpty(message = "Roles cannot be empty")
    List<String> roles
) {
    public CreateAdminUserRequest {
        // Validate that at least one role is provided and it includes ADMIN
        if (roles != null && !roles.contains("ADMIN")) {
            throw new IllegalArgumentException("ADMIN role is required");
        }
    }
}
