package com.taskgo.userservice.infrastructure.rest.controller;

import com.taskgo.userservice.application.query.GetUserHandler;
import com.taskgo.userservice.application.query.ListUsersHandler;
import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.infrastructure.rest.dto.request.ListUsersRequest;
import com.taskgo.userservice.infrastructure.rest.dto.response.UserResponse;
import com.taskgo.userservice.infrastructure.rest.mapper.UserRestMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Queries", description = "User management query operations")
public class UserQueryController {
    
    private final GetUserHandler getUserHandler;
    private final ListUsersHandler listUsersHandler;
    private final UserRestMapper userRestMapper;
    
    public UserQueryController(
            GetUserHandler getUserHandler,
            ListUsersHandler listUsersHandler,
            UserRestMapper userRestMapper) {
        this.getUserHandler = getUserHandler;
        this.listUsersHandler = listUsersHandler;
        this.userRestMapper = userRestMapper;
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve user profile by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User found"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserFallback")
    @Retry(name = "userService")
    public ResponseEntity<UserResponse> getUser(@PathVariable String id) {
        UserId userId = UserId.of(id);
        User user = getUserHandler.handle(userId);
        return ResponseEntity.ok(userRestMapper.toResponse(user));
    }
    
    @GetMapping
    @Operation(summary = "List users", description = "List users with filtering and pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
        @ApiResponse(responseCode = "403", description = "Access denied - admin only")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "userService", fallbackMethod = "listUsersFallback")
    @Retry(name = "userService")
    public ResponseEntity<Page<UserResponse>> listUsers(@ModelAttribute ListUsersRequest request) {
        Page<User> userPage = listUsersHandler.handle(
            request.email(),
            request.status(),
            request.page(),
            request.size(),
            request.sortBy(),
            request.sortDirection()
        );
        
        Page<UserResponse> responsePage = userPage.map(userRestMapper::toResponse);
        return ResponseEntity.ok(responsePage);
    }
    
    // Fallback methods
    public ResponseEntity<UserResponse> getUserFallback(String id, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
    
    public ResponseEntity<Page<UserResponse>> listUsersFallback(ListUsersRequest request, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}