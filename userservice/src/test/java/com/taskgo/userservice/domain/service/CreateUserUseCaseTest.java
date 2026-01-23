package com.taskgo.userservice.domain.service;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.model.Role;
import com.taskgo.userservice.domain.model.EncryptedPassword;
import com.taskgo.userservice.domain.model.command.CreateUserCommand;
import com.taskgo.userservice.domain.exception.EmailAlreadyExistsException;
import com.taskgo.userservice.domain.event.DomainEvent;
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

class CreateUserUseCaseTest {

    @Mock
    private UserWriteRepository userWriteRepository;
    
    @Mock
    private PasswordValidator passwordValidator;

    private CreateUserUseCase createUserUseCase;
    private CreateUserCommand createCommand;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        createUserUseCase = new CreateUserUseCase(userWriteRepository);
        
        createCommand = new CreateUserCommand(
            Email.of("test@example.com"),
            EncryptedPassword.fromHash("$2a$10$hashedPasswordForTesting"),
            UserProfile.builder()
                .firstName("John")
                .lastName("Doe")
                .build()
        );
    }

    @Test
    @DisplayName("Should create user successfully")
    void shouldCreateUserSuccessfully() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(false);
        doNothing().when(passwordValidator).validate("ValidPassword123!");

        // When
        User createdUser = createUserUseCase.create(createCommand);

        // Then
        assertThat(createdUser).isNotNull();
        assertThat(createdUser.getEmail()).isEqualTo(createCommand.email());
        assertThat(createdUser.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(createdUser.getRoles()).containsExactly(Role.USER);
        assertThat(createdUser.getVersion()).isEqualTo(0L);
        
        // Verify interactions
        verify(userWriteRepository).existsByEmail(createCommand.email());
        verify(userWriteRepository).save(createdUser);
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> createUserUseCase.create(createCommand))
            .isInstanceOf(EmailAlreadyExistsException.class)
            .hasMessage("Email already registered: test@example.com");
        
        // Verify interactions
        verify(userWriteRepository).existsByEmail(createCommand.email());
        verify(userWriteRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should validate password before creating user")
    void shouldValidatePasswordBeforeCreatingUser() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(false);

        CreateUserCommand invalidCommand = new CreateUserCommand(
            Email.of("test@example.com"),
            EncryptedPassword.fromHash("$2a$10$invalidHashedPassword"),
            UserProfile.builder()
                .firstName("John")
                .lastName("Doe")
                .build()
        );

        // When & Then
        assertThatThrownBy(() -> createUserUseCase.create(invalidCommand))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Invalid password");
        
        // Verify interactions
        verify(userWriteRepository).existsByEmail(invalidCommand.email());
        verify(passwordValidator).validate("InvalidPassword");
        verify(userWriteRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should create user with different valid data")
    void shouldCreateUserWithDifferentValidData() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(false);
        doNothing().when(passwordValidator).validate(anyString());

        CreateUserCommand differentCommand = new CreateUserCommand(
            Email.of("different@example.com"),
            EncryptedPassword.fromHash("$2a$10$differentHashedPassword"),
            UserProfile.builder()
                .firstName("Jane")
                .lastName("Smith")
                .avatarUrl("https://example.com/avatar.jpg")
                .phoneNumber("+1234567890")
                .timezone("America/New_York")
                .build()
        );

        // When
        User createdUser = createUserUseCase.create(differentCommand);

        // Then
        assertThat(createdUser.getEmail()).isEqualTo(Email.of("different@example.com"));
        assertThat(createdUser.getProfile().getFirstName()).isEqualTo("Jane");
        assertThat(createdUser.getProfile().getLastName()).isEqualTo("Smith");
        assertThat(createdUser.getProfile().getAvatarUrl()).isEqualTo("https://example.com/avatar.jpg");
        assertThat(createdUser.getProfile().getPhoneNumber()).isEqualTo("+1234567890");
        assertThat(createdUser.getProfile().getTimezone()).isEqualTo("America/New_York");
        
        // Verify interactions
        verify(userWriteRepository).existsByEmail(differentCommand.email());
        verify(passwordValidator).validate("AnotherPassword123!");
        verify(userWriteRepository).save(createdUser);
    }

    @Test
    @DisplayName("Should create user that publishes domain events")
    void shouldCreateUserThatPublishesDomainEvents() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(false);
        doNothing().when(passwordValidator).validate("ValidPassword123!");

        // When
        User createdUser = createUserUseCase.create(createCommand);

        // Then
        List<DomainEvent> events = createdUser.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0).getEventType()).isEqualTo("UserCreated");
        
        // Verify interactions
        verify(userWriteRepository).save(createdUser);
    }

    @Test
    @DisplayName("Should not save user if validation fails")
    void shouldNotSaveUserIfValidationFails() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(false);
        doThrow(new IllegalArgumentException("Password too weak"))
            .when(passwordValidator).validate("WeakPassword");

        // When & Then
        assertThatThrownBy(() -> createUserUseCase.create(createCommand))
            .isInstanceOf(IllegalArgumentException.class);
        
        // Verify user was not saved
        verify(userWriteRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should handle repository existsByEmail exception")
    void shouldHandleRepositoryExistsByEmailException() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class)))
            .thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertThatThrownBy(() -> createUserUseCase.create(createCommand))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Database error");
        
        // Verify no further interactions
        verify(passwordValidator, never()).validate(anyString());
        verify(userWriteRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should handle repository save exception")
    void shouldHandleRepositorySaveException() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(false);
        doNothing().when(passwordValidator).validate("ValidPassword123!");
        doThrow(new RuntimeException("Save failed"))
            .when(userWriteRepository).save(any(User.class));

        // When & Then
        assertThatThrownBy(() -> createUserUseCase.create(createCommand))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Save failed");
        
        // Verify interactions
        verify(userWriteRepository).existsByEmail(createCommand.email());
        verify(passwordValidator).validate("ValidPassword123!");
        verify(userWriteRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should create user with minimal valid data")
    void shouldCreateUserWithMinimalValidData() {
        // Given
        when(userWriteRepository.existsByEmail(any(Email.class))).thenReturn(false);
        doNothing().when(passwordValidator).validate("ValidPassword123!");

        CreateUserCommand minimalCommand = new CreateUserCommand(
            Email.of("minimal@example.com"),
            EncryptedPassword.fromHash("$2a$10$minimalHashedPassword"),
            UserProfile.builder()
                .firstName("A")
                .lastName("B")
                .build()
        );

        // When
        User createdUser = createUserUseCase.create(minimalCommand);

        // Then
        assertThat(createdUser.getEmail()).isEqualTo(Email.of("minimal@example.com"));
        assertThat(createdUser.getProfile().getFirstName()).isEqualTo("A");
        assertThat(createdUser.getProfile().getLastName()).isEqualTo("B");
        assertThat(createdUser.getProfile().getAvatarUrl()).isNull();
        assertThat(createdUser.getProfile().getPhoneNumber()).isNull();
        assertThat(createdUser.getProfile().getTimezone()).isEqualTo("UTC");
        
        // Verify interactions
        verify(userWriteRepository).existsByEmail(minimalCommand.email());
        verify(passwordValidator).validate("ValidPassword123!");
        verify(userWriteRepository).save(createdUser);
    }
}