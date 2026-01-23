package com.taskgo.userservice.infrastructure.rest.controller;

import com.taskgo.userservice.application.command.CreateAdminUserCommand;
import com.taskgo.userservice.application.command.CreateAdminUserHandler;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.Role;
import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.infrastructure.rest.dto.request.CreateAdminUserRequest;
import com.taskgo.userservice.infrastructure.rest.dto.response.UserResponse;
import com.taskgo.userservice.infrastructure.rest.mapper.UserRestMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/users")
@Tag(name = "Admin User Management", description = "Administrative user management operations")
public class AdminUserController {
    
    private final CreateAdminUserHandler createAdminUserHandler;
    private final UserRestMapper userRestMapper;
    
    public AdminUserController(CreateAdminUserHandler createAdminUserHandler, UserRestMapper userRestMapper) {
        this.createAdminUserHandler = createAdminUserHandler;
        this.userRestMapper = userRestMapper;
    }
    
    @PostMapping
    @Operation(summary = "Create admin user", description = "Create a new user with administrative privileges")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Admin user created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required"),
        @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "adminService", fallbackMethod = "createAdminUserFallback")
    @Retry(name = "adminService")
    public ResponseEntity<UserResponse> createAdminUser(@Valid @RequestBody CreateAdminUserRequest request) {
        // Convert roles from strings to Role enum
        List<Role> roles = request.roles().stream()
                .map(Role::fromString)
                .collect(Collectors.toList());
        
        CreateAdminUserCommand command = new CreateAdminUserCommand(
            Email.of(request.email()),
            request.password(),
            UserProfile.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .avatarUrl(request.avatarUrl())
                .phoneNumber(request.phoneNumber())
                .timezone(request.timezone())
                .build(),
            roles
        );
        
        User user = createAdminUserHandler.handle(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(userRestMapper.toResponse(user));
    }
    
    // Fallback method
    public ResponseEntity<UserResponse> createAdminUserFallback(CreateAdminUserRequest request, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}
