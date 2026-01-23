package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.service.AuthenticateUserUseCase;
import com.taskgo.userservice.infrastructure.security.service.InfrastructureAuthenticationService;
import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserAuthenticated;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticateUserHandlerTest {

    @Mock
    private AuthenticateUserUseCase authenticateUserUseCase;
    
    @Mock
    private UserReadRepository userReadRepository;
    
    private AuthenticateUserHandler authenticateUserHandler;
    private InfrastructureAuthenticationService infrastructureAuthenticationService;
    
    @BeforeEach
    void setUp() {
        infrastructureAuthenticationService = mock(InfrastructureAuthenticationService.class);
        authenticateUserHandler = new AuthenticateUserHandler(infrastructureAuthenticationService);
    }
    
    @Test
    @DisplayName("Should authenticate user successfully")
    void shouldAuthenticateUserSuccessfully() {
        // Given
        String email = "test@example.com";
        String password = "password123";
        String clientIp = "192.168.1.1";
        String userAgent = "Mozilla/5.0";
        
        UserId userId = UserId.generate();
        User mockUser = createMockUser(userId);
        UserAuthenticated mockAuthResult = createMockUserAuthenticated(userId);
        
        when(userReadRepository.findByEmail(any(Email.class)))
            .thenReturn(Optional.of(mockUser));
        when(authenticateUserUseCase.authenticate(any(), any(), any(), any()))
            .thenReturn(mockAuthResult);
        
        // When
        UserAuthenticated result = authenticateUserHandler.handle(email, password, clientIp, userAgent);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(userId);
        
        verify(userReadRepository).findByEmail(Email.of("test@example.com"));
        verify(authenticateUserUseCase).authenticate(userId, "password123", "192.168.1.1", "Mozilla/5.0");
    }
    
    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        String email = "nonexistent@example.com";
        String password = "password123";
        String clientIp = "192.168.1.1";
        String userAgent = "Mozilla/5.0";
        
        when(userReadRepository.findByEmail(any(Email.class)))
            .thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> authenticateUserHandler.handle(email, password, clientIp, userAgent))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found with email: nonexistent@example.com");
        
        verify(authenticateUserUseCase, never()).authenticate(any(), any(), any(), any());
    }
    
    @Test
    @DisplayName("Should propagate authentication exceptions")
    void shouldPropagateAuthenticationExceptions() {
        // Given
        String email = "test@example.com";
        String password = "wrongpassword";
        String clientIp = "192.168.1.1";
        String userAgent = "Mozilla/5.0";
        
        UserId userId = UserId.generate();
        User mockUser = createMockUser(userId);
        
        when(userReadRepository.findByEmail(any(Email.class)))
            .thenReturn(Optional.of(mockUser));
        when(authenticateUserUseCase.authenticate(any(), any(), any(), any()))
            .thenThrow(new RuntimeException("Invalid credentials"));
        
        // When & Then
        assertThatThrownBy(() -> authenticateUserHandler.handle(email, password, clientIp, userAgent))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Invalid credentials");
        
        verify(authenticateUserUseCase).authenticate(userId, "wrongpassword", "192.168.1.1", "Mozilla/5.0");
    }
    
    private User createMockUser(UserId userId) {
        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn(Email.of("test@example.com"));
        return user;
    }
    
    private UserAuthenticated createMockUserAuthenticated(UserId userId) {
        return new UserAuthenticated(
            userId,
            Email.of("test@example.com"),
            java.util.List.of(com.taskgo.userservice.domain.model.Role.USER)
        );
    }
}