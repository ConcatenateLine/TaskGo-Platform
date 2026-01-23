package com.taskgo.userservice.domain.model;

import com.taskgo.userservice.domain.event.UserCreatedEvent;
import com.taskgo.userservice.domain.event.UserUpdatedEvent;
import com.taskgo.userservice.domain.event.PasswordChangedEvent;
import com.taskgo.userservice.domain.event.UserStatusChangedEvent;
import com.taskgo.userservice.domain.event.UserDeletedEvent;
import com.taskgo.userservice.domain.event.DomainEvent;
import com.taskgo.userservice.domain.exception.UserSuspendedException;
import com.taskgo.userservice.domain.exception.InvalidCredentialsException;
import com.taskgo.userservice.infrastructure.security.service.PasswordEncoder;
import com.taskgo.userservice.domain.model.command.CreateUserCommand;
import com.taskgo.userservice.domain.model.command.UpdateUserCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class UserTest {

    private PasswordEncoder passwordEncoder;
    private CreateUserCommand createCommand;
    private UpdateUserCommand updateCommand;

    @BeforeEach
    void setUp() {
        passwordEncoder = new PasswordEncoder(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder());
        createCommand = CreateUserCommand.of(
            Email.of("test@example.com"),
            EncryptedPassword.of("Str0ngP@ssw0rd!"),
            UserProfile.builder()
                .firstName("John")
                .lastName("Doe")
                .build()
        );
        updateCommand = UpdateUserCommand.of(
            UserProfile.builder()
                .firstName("Jane")
                .lastName("Smith")
                .build()
        );
    }

    @Test
    @DisplayName("Should create user with valid data")
    void shouldCreateUserWithValidData() {
        // When
        User user = User.create(createCommand);

        // Then
        assertThat(user.getId()).isNotNull();
        assertThat(user.getEmail().getValue()).isEqualTo("test@example.com");
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getRoles()).containsExactly(Role.USER);
        assertThat(user.getVersion()).isEqualTo(0L);
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
        assertThat(user.getDeletedAt()).isNull();
    }

    @Test
    @DisplayName("Should publish UserCreatedEvent when user is created")
    void shouldPublishUserCreatedEventWhenUserIsCreated() {
        // When
        User user = User.create(createCommand);

        // Then
        List<DomainEvent> events = user.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(UserCreatedEvent.class);
        
        UserCreatedEvent event = (UserCreatedEvent) events.get(0);
        assertThat(event.getAggregateId()).isEqualTo(user.getId().toString());
        assertThat(event.getAggregateType()).isEqualTo("User");
        assertThat(event.getAggregateVersion()).isEqualTo(0L);
    }

    @Test
    @DisplayName("Should throw exception when trying to authenticate at domain level")
    void shouldThrowExceptionWhenTryingToAuthenticateAtDomainLevel() {
        // Given
        User user = User.create(createCommand);
        user.clearDomainEvents();

        // When & Then
        assertThatThrownBy(() -> user.authenticate("Str0ngP@ssw0rd!", "127.0.0.1", "Mozilla/5.0"))
            .isInstanceOf(UnsupportedOperationException.class)
            .hasMessage("Authentication must be handled at infrastructure level using InfrastructureAuthenticationService");
        
        // Verify no event was published
        assertThat(user.getDomainEvents()).isEmpty();
    }

    @Test
    @DisplayName("Should throw exception when trying to authenticate suspended user at domain level")
    void shouldThrowExceptionWhenTryingToAuthenticateSuspendedUserAtDomainLevel() {
        // Given
        User user = User.create(createCommand);
        user.suspend();
        user.clearDomainEvents();

        // When & Then
        assertThatThrownBy(() -> user.authenticate("Str0ngP@ssw0rd!", "127.0.0.1", "Mozilla/5.0"))
            .isInstanceOf(UserSuspendedException.class)
            .hasMessage("User account is not active");
        
        // Verify no event was published
        assertThat(user.getDomainEvents()).isEmpty();
    }

    @Test
    @DisplayName("Should throw exception when trying to authenticate with invalid password at domain level")
    void shouldThrowExceptionWhenTryingToAuthenticateWithInvalidPasswordAtDomainLevel() {
        // Given
        User user = User.create(createCommand);
        user.clearDomainEvents();

        // When & Then
        assertThatThrownBy(() -> user.authenticate("WrongPassword", "127.0.0.1", "Mozilla/5.0"))
            .isInstanceOf(UnsupportedOperationException.class)
            .hasMessage("Authentication must be handled at infrastructure level using InfrastructureAuthenticationService");
        
        // Verify no event was published
        assertThat(user.getDomainEvents()).isEmpty();
    }

    @Test
    @DisplayName("Should update user profile")
    void shouldUpdateUserProfile() {
        // Given
        User user = User.create(createCommand);
        user.clearDomainEvents();

        // When
        user.updateProfile(updateCommand);

        // Then
        assertThat(user.getProfile().getFirstName()).isEqualTo("Jane");
        assertThat(user.getProfile().getLastName()).isEqualTo("Smith");
        assertThat(user.getVersion()).isEqualTo(1L);
        
        // Verify update event was published
        List<DomainEvent> events = user.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(UserUpdatedEvent.class);
    }

    @Test
    @DisplayName("Should change password when forced by admin")
    void shouldChangePasswordWhenForcedByAdmin() {
        // Given
        User user = User.create(createCommand);
        user.clearDomainEvents();

        // When
        user.changePassword( "N3wP@ssw0rd!", passwordEncoder, true);

        // Then
        assertThat(user.getVersion()).isEqualTo(1L);
        
        // Verify password change event was published
        List<DomainEvent> events = user.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(PasswordChangedEvent.class);
    }

    @Test
    @DisplayName("Should throw exception when changing password with invalid current password")
    void shouldThrowExceptionWhenChangingPasswordWithInvalidCurrentPassword() {
        // Given
        User user = User.create(createCommand);
        user.clearDomainEvents();

        // When & Then
        assertThatThrownBy(() -> user.changePassword("NewPassword456!", passwordEncoder, false))
            .isInstanceOf(InvalidCredentialsException.class)
            .hasMessage("Current password is incorrect");
        
        // Verify no event was published
        assertThat(user.getDomainEvents()).isEmpty();
    }

    @Test
    @DisplayName("Should suspend user")
    void shouldSuspendUser() {
        // Given
        User user = User.create(createCommand);
        user.clearDomainEvents();

        // When
        user.suspend();

        // Then
        assertThat(user.getStatus()).isEqualTo(UserStatus.SUSPENDED);
        assertThat(user.getVersion()).isEqualTo(1L);
        
        // Verify status change event was published
        List<DomainEvent> events = user.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(UserStatusChangedEvent.class);
    }

    @Test
    @DisplayName("Should activate suspended user")
    void shouldActivateSuspendedUser() {
        // Given
        User user = User.create(createCommand);
        user.suspend();
        user.clearDomainEvents();

        // When
        user.activate();

        // Then
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getVersion()).isEqualTo(2L);
        
        // Verify status change event was published
        List<DomainEvent> events = user.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(UserStatusChangedEvent.class);
    }

    @Test
    @DisplayName("Should delete user")
    void shouldDeleteUser() {
        // Given
        User user = User.create(createCommand);
        user.clearDomainEvents();

        // When
        user.delete("User requested deletion");

        // Then
        assertThat(user.getStatus()).isEqualTo(UserStatus.DELETED);
        assertThat(user.getDeletedAt()).isNotNull();
        assertThat(user.getVersion()).isEqualTo(1L);
        
        // Verify deletion event was published
        List<DomainEvent> events = user.getDomainEvents();
        assertThat(events).hasSize(1);
        assertThat(events.get(0)).isInstanceOf(UserDeletedEvent.class);
    }

    @Test
    @DisplayName("Should clear domain events")
    void shouldClearDomainEvents() {
        // When
        User user = User.create(createCommand);

        // When
        user.clearDomainEvents();

        // Then
        assertThat(user.getDomainEvents()).isEmpty();
    }

    @Test
    @DisplayName("Should increment version on each update")
    void shouldIncrementVersionOnEachUpdate() {
        // Given
        User user = User.create(createCommand);

        // When
        long initialVersion = user.getVersion();
        user.updateProfile(updateCommand);
        long afterUpdateVersion = user.getVersion();
        user.changePassword("N3wP@ssw0rd!", passwordEncoder, true);
        long afterPasswordChangeVersion = user.getVersion();
        user.suspend();
        long afterSuspendVersion = user.getVersion();

        // Then
        assertThat(initialVersion).isEqualTo(0L);
        assertThat(afterUpdateVersion).isEqualTo(1L);
        assertThat(afterPasswordChangeVersion).isEqualTo(2L);
        assertThat(afterSuspendVersion).isEqualTo(3L);
    }
}