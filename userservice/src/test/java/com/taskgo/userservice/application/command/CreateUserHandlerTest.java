package com.taskgo.userservice.application.command;

import com.taskgo.userservice.domain.service.CreateUserUseCase;
import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.port.event.UserEventPublisher;
import com.taskgo.userservice.domain.event.UserCreatedEvent;
import com.taskgo.userservice.domain.model.command.CreateUserCommand;
import com.taskgo.userservice.domain.model.Email;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.EncryptedPassword;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserHandlerTest {

    @Mock
    private CreateUserUseCase createUserUseCase;
    
    @Mock
    private UserEventPublisher eventPublisher;
    
    private CreateUserHandler createUserHandler;
    
    @BeforeEach
    void setUp() {
        createUserHandler = new CreateUserHandler(createUserUseCase, eventPublisher);
    }
    
    @Test
    @DisplayName("Should handle user creation successfully")
    void shouldHandleUserCreationSuccessfully() {
        // Given
        Email email = Email.of("test@example.com");
        UserProfile profile = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .build();
        CreateUserCommand command = new CreateUserCommand(email, EncryptedPassword.fromHash("$2a$10$securePassHash"), profile);
        
        User mockUser = createMockUser();
        when(createUserUseCase.create(any())).thenReturn(mockUser);
        
        // When
        createUserHandler.handle(command);
        
        // Then
        verify(createUserUseCase).create(command);
        verify(eventPublisher).publish(any(UserCreatedEvent.class));
        
        ArgumentCaptor<UserCreatedEvent> eventCaptor = ArgumentCaptor.forClass(UserCreatedEvent.class);
        verify(eventPublisher).publish(eventCaptor.capture());
        
        UserCreatedEvent publishedEvent = eventCaptor.getValue();
        assertThat(publishedEvent.getAggregateId()).isEqualTo(mockUser.getId());
        assertThat(publishedEvent.getEmail()).isEqualTo(mockUser.getEmail());
    }
    
    @Test
    @DisplayName("Should propagate exceptions from use case")
    void shouldPropagateExceptionsFromUseCase() {
        // Given
        Email email = Email.of("test@example.com");
        UserProfile profile = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .build();
        CreateUserCommand command = new CreateUserCommand(email, EncryptedPassword.fromHash("$2a$10$securePassHash"), profile);
        
        when(createUserUseCase.create(any()))
            .thenThrow(new RuntimeException("Email already exists"));
        
        // When & Then
        assertThatThrownBy(() -> createUserHandler.handle(command))
            .isInstanceOf(RuntimeException.class)
            .hasMessage("Email already exists");
        
        verify(eventPublisher, never()).publish(any());
    }
    
    @Test
    @DisplayName("Should handle null DTO gracefully")
    void shouldHandleNullDtoGracefully() {
        // When & Then
        assertThatThrownBy(() -> createUserHandler.handle(null))
            .isInstanceOf(NullPointerException.class);
        
        verify(createUserUseCase, never()).create(any());
        verify(eventPublisher, never()).publish(any());
    }
    
    private User createMockUser() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(com.taskgo.userservice.domain.model.UserId.generate());
        when(user.getEmail()).thenReturn(com.taskgo.userservice.domain.model.Email.of("test@example.com"));
        when(user.getDomainEvents()).thenReturn(java.util.List.of(new UserCreatedEvent(
            com.taskgo.userservice.domain.model.UserId.generate(),
            com.taskgo.userservice.domain.model.Email.of("test@example.com"),
            com.taskgo.userservice.domain.model.UserProfile.builder().build(),
            java.util.List.of(com.taskgo.userservice.domain.model.Role.USER),
            1L
        )));
        return user;
    }
}