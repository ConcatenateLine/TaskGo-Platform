package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.model.Role;
import com.taskgo.userservice.domain.model.command.UpdateUserCommand;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.port.repository.UserWriteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UpdateUserUseCaseTest {

    @Mock
    private UserReadRepository userReadRepository;
    
    @Mock
    private UserWriteRepository userWriteRepository;

    private UpdateUserUseCase updateUserUseCase;
    private UserId userId;
    private User existingUser;
    private UpdateUserCommand updateCommand;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        updateUserUseCase = new UpdateUserUseCase(userReadRepository, userWriteRepository);
        
        userId = UserId.generate();
        
        existingUser = new User(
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
        
        updateCommand = new UpdateUserCommand(
            UserProfile.builder()
                .firstName("Jane")
                .lastName("Smith")
                .avatarUrl("https://example.com/new-avatar.jpg")
                .phoneNumber("+1234567890")
                .timezone("America/New_York")
                .build()
        );
    }

    @Test
    @DisplayName("Should update user profile successfully")
    void shouldUpdateUserProfileSuccessfully() {
        // Given
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.of(existingUser));

        // When
        User updatedUser = updateUserUseCase.updateProfile(userId, updateCommand);

        // Then
        assertThat(updatedUser).isNotNull();
        assertThat(updatedUser.getId()).isEqualTo(userId);
        assertThat(updatedUser.getProfile().getFirstName()).isEqualTo("Jane");
        assertThat(updatedUser.getProfile().getLastName()).isEqualTo("Smith");
        assertThat(updatedUser.getProfile().getAvatarUrl()).isEqualTo("https://example.com/new-avatar.jpg");
        assertThat(updatedUser.getProfile().getPhoneNumber()).isEqualTo("+1234567890");
        assertThat(updatedUser.getProfile().getTimezone()).isEqualTo("America/New_York");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(updatedUser);
    }

    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.empty());

        // When & Then
        assertThatThrownBy(() -> updateUserUseCase.updateProfile(userId, updateCommand))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found: " + userId.getValue());
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user with partial profile data")
    void shouldUpdateUserWithPartialProfileData() {
        // Given
        UpdateUserCommand partialCommand = new UpdateUserCommand(
            UserProfile.builder()
                .firstName("Alice")
                .lastName("Johnson")
                .build()
        );
        
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.of(existingUser));

        // When
        User updatedUser = updateUserUseCase.updateProfile(userId, partialCommand);

        // Then
        assertThat(updatedUser.getProfile().getFirstName()).isEqualTo("Alice");
        assertThat(updatedUser.getProfile().getLastName()).isEqualTo("Johnson");
        // Other fields should remain as they were (null in this case since original user had minimal profile)
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(updatedUser);
    }

    @Test
    @DisplayName("Should update user with minimal profile changes")
    void shouldUpdateUserWithMinimalProfileChanges() {
        // Given
        UpdateUserCommand minimalCommand = new UpdateUserCommand(
            UserProfile.builder()
                .firstName("Bob")
                .lastName("Smith")
                .build()
        );
        
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.of(existingUser));

        // When
        User updatedUser = updateUserUseCase.updateProfile(userId, minimalCommand);

        // Then
        assertThat(updatedUser.getProfile().getFirstName()).isEqualTo("Bob");
        assertThat(updatedUser.getProfile().getLastName()).isEqualTo("Smith");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(updatedUser);
    }

    @Test
    @DisplayName("Should handle repository read exception")
    void shouldHandleRepositoryReadException() {
        // Given
        when(userReadRepository.findById(userId))
            .thenThrow(new RuntimeException("Database read error"));

        // When & Then
        assertThatThrownBy(() -> updateUserUseCase.updateProfile(userId, updateCommand))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Database read error");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should handle repository write exception")
    void shouldHandleRepositoryWriteException() {
        // Given
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.of(existingUser));
        doThrow(new RuntimeException("Database write error"))
            .when(userWriteRepository).save(any(User.class));

        // When & Then
        assertThatThrownBy(() -> updateUserUseCase.updateProfile(userId, updateCommand))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Database write error");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user and preserve other attributes")
    void shouldUpdateUserAndPreserveOtherAttributes() {
        // Given
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.of(existingUser));

        // When
        User updatedUser = updateUserUseCase.updateProfile(userId, updateCommand);

        // Then
        assertThat(updatedUser.getId()).isEqualTo(userId);
        assertThat(updatedUser.getEmail()).isEqualTo(Email.of("test@example.com"));
        assertThat(updatedUser.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(updatedUser.getRoles()).containsExactly(Role.USER);
        assertThat(updatedUser.getVersion()).isEqualTo(1L); // Should be incremented
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(updatedUser);
    }

    @Test
    @DisplayName("Should update suspended user profile")
    void shouldUpdateSuspendedUserProfile() {
        // Given
        User suspendedUser = new User(
            userId,
            Email.of("suspended@example.com"),
            com.taskgo.userservice.domain.model.EncryptedPassword.fromHash("hashedPassword"),
            UserProfile.builder()
                .firstName("Suspended")
                .lastName("User")
                .build(),
            UserStatus.SUSPENDED,
            List.of(Role.USER),
            0L,
            java.time.LocalDateTime.now(),
            java.time.LocalDateTime.now(),
            null
        );
        
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.of(suspendedUser));

        // When
        User updatedUser = updateUserUseCase.updateProfile(userId, updateCommand);

        // Then
        assertThat(updatedUser.getStatus()).isEqualTo(UserStatus.SUSPENDED); // Status unchanged
        assertThat(updatedUser.getProfile().getFirstName()).isEqualTo("Jane");
        assertThat(updatedUser.getProfile().getLastName()).isEqualTo("Smith");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(updatedUser);
    }

    @Test
    @DisplayName("Should update admin user profile")
    void shouldUpdateAdminUserProfile() {
        // Given
        User adminUser = new User(
            userId,
            Email.of("admin@example.com"),
            com.taskgo.userservice.domain.model.EncryptedPassword.fromHash("hashedPassword"),
            UserProfile.builder()
                .firstName("Admin")
                .lastName("User")
                .build(),
            UserStatus.ACTIVE,
            List.of(Role.ADMIN),
            0L,
            java.time.LocalDateTime.now(),
            java.time.LocalDateTime.now(),
            null
        );
        
        when(userReadRepository.findById(userId)).thenReturn(java.util.Optional.of(adminUser));

        // When
        User updatedUser = updateUserUseCase.updateProfile(userId, updateCommand);

        // Then
        assertThat(updatedUser.getRoles()).containsExactly(Role.ADMIN); // Roles unchanged
        assertThat(updatedUser.getProfile().getFirstName()).isEqualTo("Jane");
        assertThat(updatedUser.getProfile().getLastName()).isEqualTo("Smith");
        
        // Verify interactions
        verify(userReadRepository).findById(userId);
        verify(userWriteRepository).save(updatedUser);
    }

    @Test
    @DisplayName("Should handle multiple profile updates")
    void shouldHandleMultipleProfileUpdates() {
        // Given
        User firstUser = new User(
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
        
        User secondUser = new User(
            userId,
            Email.of("test@example.com"),
            com.taskgo.userservice.domain.model.EncryptedPassword.fromHash("hashedPassword"),
            UserProfile.builder()
                .firstName("First")
                .lastName("Update")
                .build(),
            UserStatus.ACTIVE,
            List.of(Role.USER),
            1L,
            java.time.LocalDateTime.now(),
            java.time.LocalDateTime.now(),
            null
        );

        when(userReadRepository.findById(userId))
            .thenReturn(java.util.Optional.of(firstUser))
            .thenReturn(java.util.Optional.of(secondUser));

        UpdateUserCommand firstUpdate = new UpdateUserCommand(
            UserProfile.builder()
                .firstName("First")
                .lastName("Update")
                .build()
        );

        UpdateUserCommand secondUpdate = new UpdateUserCommand(
            UserProfile.builder()
                .firstName("Second")
                .lastName("Update")
                .build()
        );

        // Mock save method
        doAnswer(invocation -> null).when(userWriteRepository).save(any(User.class));

        // When
        User firstUpdated = updateUserUseCase.updateProfile(userId, firstUpdate);
        User secondUpdated = updateUserUseCase.updateProfile(userId, secondUpdate);

        // Then
        assertThat(firstUpdated.getProfile().getFirstName()).isEqualTo("First");
        assertThat(firstUpdated.getVersion()).isEqualTo(1L);
        assertThat(secondUpdated.getProfile().getFirstName()).isEqualTo("Second");
        assertThat(secondUpdated.getVersion()).isEqualTo(2L);
        
        // Verify interactions
        verify(userReadRepository, times(2)).findById(userId);
        verify(userWriteRepository, times(2)).save(any(User.class));
    }
}