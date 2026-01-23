package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserAuthenticated;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.model.Role;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.domain.exception.UserSuspendedException;
import com.taskgo.userservice.domain.exception.InvalidCredentialsException;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticateUserUseCaseTest {

    @Mock
    private UserReadRepository userReadRepository;

    private AuthenticateUserUseCase authenticateUserUseCase;
    private UserId userId;
    private User activeUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authenticateUserUseCase = new AuthenticateUserUseCase(userReadRepository);
        
        userId = UserId.generate();
        
        // Create active user for testing
        activeUser = new User(
            userId,
            Email.of("test@example.com"),
            com.taskgo.userservice.domain.model.EncryptedPassword.fromHash("hashedPassword"),
            UserProfile.builder()
                .firstName("John")
                .lastName("Doe")
                .build(),
            UserStatus.ACTIVE,
            List.of(Role.USER),
            0L,
            java.time.LocalDateTime.now(),
            java.time.LocalDateTime.now(),
            null
        );
    }

    @Test
    @DisplayName("Should authenticate user successfully")
    void shouldAuthenticateUserSuccessfully() {
        // Given
        String rawPassword = "correctPassword";
        String clientIp = "127.0.0.1";
        String userAgent = "Mozilla/5.0";
        
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(activeUser));
        
        // Mock password matching
        User mockUser = mock(User.class);
        UserAuthenticated mockAuthenticated = new UserAuthenticated(userId, Email.of("test@example.com"), List.of(Role.USER));
        when(mockUser.authenticate(rawPassword, clientIp, userAgent)).thenReturn(mockAuthenticated);
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(mockUser));

        // When
        UserAuthenticated result = authenticateUserUseCase.authenticate(userId, rawPassword, clientIp, userAgent);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.email()).isEqualTo(Email.of("test@example.com"));
        assertThat(result.roles()).containsExactly(Role.USER);
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(mockUser).authenticate(rawPassword, clientIp, userAgent);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(userReadRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> authenticateUserUseCase.authenticate(userId, "password", "127.0.0.1", "Mozilla"))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found: " + userId.getValue());
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
    }

    @Test
    @DisplayName("Should propagate authentication exceptions")
    void shouldPropagateAuthenticationExceptions() {
        // Given
        String rawPassword = "wrongPassword";
        String clientIp = "127.0.0.1";
        String userAgent = "Mozilla/5.0";
        
        User mockUser = mock(User.class);
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(mockUser.authenticate(rawPassword, clientIp, userAgent))
            .thenThrow(new InvalidCredentialsException("Invalid credentials"));

        // When & Then
        assertThatThrownBy(() -> authenticateUserUseCase.authenticate(userId, rawPassword, clientIp, userAgent))
            .isInstanceOf(InvalidCredentialsException.class)
            .hasMessage("Invalid credentials");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(mockUser).authenticate(rawPassword, clientIp, userAgent);
    }

    @Test
    @DisplayName("Should handle suspended user authentication")
    void shouldHandleSuspendedUserAuthentication() {
        // Given
        String rawPassword = "correctPassword";
        String clientIp = "127.0.0.1";
        String userAgent = "Mozilla/5.0";
        
        User mockUser = mock(User.class);
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(mockUser.authenticate(rawPassword, clientIp, userAgent))
            .thenThrow(new UserSuspendedException("User account is not active"));

        // When & Then
        assertThatThrownBy(() -> authenticateUserUseCase.authenticate(userId, rawPassword, clientIp, userAgent))
            .isInstanceOf(UserSuspendedException.class)
            .hasMessage("User account is not active");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(mockUser).authenticate(rawPassword, clientIp, userAgent);
    }

    @Test
    @DisplayName("Should handle repository exceptions")
    void shouldHandleRepositoryExceptions() {
        // Given
        when(userReadRepository.findById(userId))
            .thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertThatThrownBy(() -> authenticateUserUseCase.authenticate(userId, "password", "127.0.0.1", "Mozilla"))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Database error");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
    }

    @Test
    @DisplayName("Should work with different client contexts")
    void shouldWorkWithDifferentClientContexts() {
        // Given
        String rawPassword = "correctPassword";
        String clientIp = "192.168.1.100";
        String userAgent = "Chrome/91.0";
        
        User mockUser = mock(User.class);
        UserAuthenticated mockAuthenticated = new UserAuthenticated(userId, Email.of("test@example.com"), List.of(Role.USER));
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(mockUser.authenticate(rawPassword, clientIp, userAgent)).thenReturn(mockAuthenticated);

        // When
        UserAuthenticated result = authenticateUserUseCase.authenticate(userId, rawPassword, clientIp, userAgent);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(userId);
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(mockUser).authenticate(rawPassword, clientIp, userAgent);
    }

    @Test
    @DisplayName("Should handle null client context gracefully")
    void shouldHandleNullClientContextGracefully() {
        // Given
        String rawPassword = "correctPassword";
        String clientIp = null;
        String userAgent = null;
        
        User mockUser = mock(User.class);
        UserAuthenticated mockAuthenticated = new UserAuthenticated(userId, Email.of("test@example.com"), List.of(Role.USER));
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(mockUser.authenticate(rawPassword, clientIp, userAgent)).thenReturn(mockAuthenticated);

        // When
        UserAuthenticated result = authenticateUserUseCase.authenticate(userId, rawPassword, clientIp, userAgent);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(userId);
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(mockUser).authenticate(rawPassword, clientIp, userAgent);
    }

    @Test
    @DisplayName("Should authenticate admin users")
    void shouldAuthenticateAdminUsers() {
        // Given
        UserId adminUserId = UserId.generate();
        String rawPassword = "adminPassword";
        String clientIp = "10.0.0.1";
        String userAgent = "AdminPanel/1.0";
        
        User mockUser = mock(User.class);
        UserAuthenticated mockAuthenticated = new UserAuthenticated(adminUserId, Email.of("admin@example.com"), List.of(Role.ADMIN));
        when(userReadRepository.findById(adminUserId)).thenReturn(Optional.of(mockUser));
        when(mockUser.authenticate(rawPassword, clientIp, userAgent)).thenReturn(mockAuthenticated);

        // When
        UserAuthenticated result = authenticateUserUseCase.authenticate(adminUserId, rawPassword, clientIp, userAgent);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo(adminUserId);
        assertThat(result.email()).isEqualTo(Email.of("admin@example.com"));
        assertThat(result.roles()).containsExactly(Role.ADMIN);
        
        // Verify interactions
        verify(userReadRepository).findById(adminUserId);
        verify(mockUser).authenticate(rawPassword, clientIp, userAgent);
    }

    @Test
    @DisplayName("Should handle multiple authentication attempts")
    void shouldHandleMultipleAuthenticationAttempts() {
        // Given
        String rawPassword = "correctPassword";
        String clientIp = "127.0.0.1";
        String userAgent = "Mozilla/5.0";
        
        User mockUser = mock(User.class);
        UserAuthenticated mockAuthenticated = new UserAuthenticated(userId, Email.of("test@example.com"), List.of(Role.USER));
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(mockUser.authenticate(rawPassword, clientIp, userAgent)).thenReturn(mockAuthenticated);

        // When - authenticate multiple times
        UserAuthenticated result1 = authenticateUserUseCase.authenticate(userId, rawPassword, clientIp, userAgent);
        UserAuthenticated result2 = authenticateUserUseCase.authenticate(userId, rawPassword, clientIp, userAgent);

        // Then
        assertThat(result1).isNotNull();
        assertThat(result2).isNotNull();
        assertThat(result1.userId()).isEqualTo(result2.userId());
        
        // Verify interactions - should be called twice
        verify(userReadRepository, times(2)).findById(userId);
        verify(mockUser, times(2)).authenticate(rawPassword, clientIp, userAgent);
    }
}