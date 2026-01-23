package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.model.*;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import com.taskgo.userservice.domain.service.PasswordValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChangePasswordHandlerTest {

    @Mock
    private UserReadRepository userReadRepository;

    @Mock
    private UserWriteRepository userWriteRepository;

    @Mock
    private PasswordValidator passwordValidator;

    @InjectMocks
    private ChangePasswordHandler changePasswordHandler;

    private User testUser;
    private UserId userId;

    @BeforeEach
    void setUp() {
        userId = UserId.generate();
        testUser = new User(
            userId,
            Email.of("test@example.com"),
            EncryptedPassword.fromHash("oldHashedPassword"),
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
    @DisplayName("Should change password successfully")
    void shouldChangePasswordSuccessfully() {
        // Given
        when(userReadRepository.findById(userId)).thenReturn(Optional.of(testUser));
        doNothing().when(userWriteRepository).save(any(User.class));

        // When
        assertDoesNotThrow(() -> changePasswordHandler.handle(userId,"NewSecurePass123!"));

        // Then
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(userReadRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UserNotFoundException.class, () -> changePasswordHandler.handle(userId, "NewSecurePass123!"));
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository, never()).save(any());
    }
}
