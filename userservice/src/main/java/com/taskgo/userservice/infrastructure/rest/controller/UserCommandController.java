package com.taskgo.userservice.infrastructure.rest.controller;

import com.taskgo.userservice.application.command.CreateUserHandler;
import com.taskgo.userservice.application.command.AuthenticateUserHandler;
import com.taskgo.userservice.application.command.UpdateUserHandler;
import com.taskgo.userservice.application.command.ChangePasswordHandler;
import com.taskgo.userservice.application.command.DeleteUserHandler;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserAuthenticated;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.infrastructure.rest.dto.request.CreateUserRequest;
import com.taskgo.userservice.infrastructure.rest.dto.request.AuthenticateUserRequest;
import com.taskgo.userservice.infrastructure.rest.dto.request.UpdateUserRequest;
import com.taskgo.userservice.infrastructure.rest.dto.request.ChangePasswordRequest;
import com.taskgo.userservice.infrastructure.rest.dto.response.UserResponse;
import com.taskgo.userservice.infrastructure.rest.dto.response.AuthenticationResponse;
import com.taskgo.userservice.infrastructure.rest.mapper.UserRestMapper;
import com.taskgo.userservice.infrastructure.security.service.AuthenticationService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "User Commands", description = "User management command operations")
public class UserCommandController {
    
    private final CreateUserHandler createUserHandler;
    private final AuthenticateUserHandler authenticateUserHandler;
    private final UpdateUserHandler updateUserHandler;
    private final ChangePasswordHandler changePasswordHandler;
    private final DeleteUserHandler deleteUserHandler;
    private final UserRestMapper userRestMapper;
    private final AuthenticationService authenticationService;
    private final UserReadRepository userReadRepository;
    
    public UserCommandController(
            CreateUserHandler createUserHandler,
            AuthenticateUserHandler authenticateUserHandler,
            UpdateUserHandler updateUserHandler,
            ChangePasswordHandler changePasswordHandler,
            DeleteUserHandler deleteUserHandler,
            UserRestMapper userRestMapper,
            AuthenticationService authenticationService,
            UserReadRepository userReadRepository) {
        this.createUserHandler = createUserHandler;
        this.authenticateUserHandler = authenticateUserHandler;
        this.updateUserHandler = updateUserHandler;
        this.changePasswordHandler = changePasswordHandler;
        this.deleteUserHandler = deleteUserHandler;
        this.userRestMapper = userRestMapper;
        this.authenticationService = authenticationService;
        this.userReadRepository = userReadRepository;
    }
    
    @PostMapping
    @Operation(summary = "Create a new user", description = "Register a new user account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User created successfully"),
        @ApiResponse(responseCode = "409", description = "Email already exists"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    // @CircuitBreaker(name = "userService", fallbackMethod = "createUserFallback")
    // @Retry(name = "userService")
    public ResponseEntity<Void> createUser(@Valid @RequestBody CreateUserRequest request) {
        createUserHandler.handle(userRestMapper.toCreateUserCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    
    @PostMapping("/authenticate")
    @Operation(summary = "Authenticate user", description = "Authenticate user with email and password")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Authentication successful"),
        @ApiResponse(responseCode = "401", description = "Invalid credentials"),
        @ApiResponse(responseCode = "403", description = "User suspended"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    // @CircuitBreaker(name = "userService", fallbackMethod = "authenticateFallback")
    // @Retry(name = "userService")
    public ResponseEntity<AuthenticationResponse> authenticate(@Valid @RequestBody AuthenticateUserRequest request, 
                                                             HttpServletRequest httpRequest) {
        String clientIp = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        UserAuthenticated authenticated = authenticateUserHandler.handle(
            request.email(), request.password(), clientIp, userAgent
        );
        
        // Generate JWT token using authenticated user details
        UserDetails userDetails = authenticationService.loadUserByUsername(request.email());
        org.springframework.security.core.Authentication authentication = 
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        String token = authenticationService.generateToken(authentication);
        
        AuthenticationResponse response = userRestMapper.toAuthenticationResponse(authenticated, token);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update user profile", description = "Update user profile information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User updated successfully"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @CircuitBreaker(name = "userService", fallbackMethod = "updateUserFallback")
    @Retry(name = "userService")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // Authorization check - user can only update their own profile or admin
        if (!isAuthorized(id, userDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        UserId userId = UserId.of(id);
        User user = updateUserHandler.handle(userId, userRestMapper.toUpdateUserCommand(request));
        return ResponseEntity.ok(userRestMapper.toResponse(user));
    }
    
    @PostMapping("/{id}/change-password")
    @Operation(summary = "Change password", description = "Change user password")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Password changed successfully"),
        @ApiResponse(responseCode = "401", description = "Invalid current password"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    // @CircuitBreaker(name = "userService", fallbackMethod = "changePasswordFallback")
    // @Retry(name = "userService")
    public ResponseEntity<Void> changePassword(
            @PathVariable String id,
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            HttpServletRequest httpRequest) {
        
        // Authorization check - user can only change their own password or admin
        if (!isAuthorized(id, userDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        // Check if current user is admin
        boolean isAdmin = userDetails.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        
        UserId userId = UserId.of(id);
        
        // If not admin, verify current password before allowing change
        if (!isAdmin) {
            // Authenticate user with current password to verify it's correct
            try {
                authenticateUserHandler.handle(
                    userDetails.getUsername(), 
                    request.currentPassword(), 
                    getClientIp(httpRequest), 
                    httpRequest.getHeader("User-Agent")
                );
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        }
        
        changePasswordHandler.handle(userId, request.newPassword());
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Soft delete user account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "User deleted successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    // @CircuitBreaker(name = "userService", fallbackMethod = "deleteUserFallback")
    // @Retry(name = "userService")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // Authorization check - user can only delete their own account or admin
        if (!isAuthorized(id, userDetails)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        UserId userId = UserId.of(id);
        deleteUserHandler.handle(userId);
        return ResponseEntity.noContent().build();
    }
    
    // Fallback methods
    public ResponseEntity<Void> createUserFallback(CreateUserRequest request, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
    
    public ResponseEntity<AuthenticationResponse> authenticateFallback(AuthenticateUserRequest request, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
    
    public ResponseEntity<UserResponse> updateUserFallback(String id, UpdateUserRequest request, UserDetails userDetails, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
    
    public ResponseEntity<Void> changePasswordFallback(String id, ChangePasswordRequest request, UserDetails userDetails, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
    
    public ResponseEntity<Void> deleteUserFallback(String id, UserDetails userDetails, Exception ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
    
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
    
    private boolean isAuthorized(String targetUserId, UserDetails userDetails) {
        String currentUserEmail = userDetails.getUsername();
        
        // Check if user is admin
        boolean isAdmin = userDetails.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        
        if (isAdmin) {
            return true;
        }
        
        // Check if user is updating their own profile
        // We need to get the current user's ID to compare with targetUserId
        try {
            User currentUser = userReadRepository.findByEmail(Email.of(currentUserEmail))
                .orElseThrow(() -> new RuntimeException("User not found: " + currentUserEmail));
            return currentUser.getId().getValue().toString().equals(targetUserId);
        } catch (Exception e) {
            return false;
        }
    }
}