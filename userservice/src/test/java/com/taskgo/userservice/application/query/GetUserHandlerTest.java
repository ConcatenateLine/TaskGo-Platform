package com.taskgo.userservice.application.query;

import com.taskgo.userservice.domain.model.User;
import com.taskgo.userservice.domain.model.UserId;
import com.taskgo.userservice.domain.model.UserProfile;
import com.taskgo.userservice.domain.model.UserStatus;
import com.taskgo.userservice.domain.model.Role;
import com.taskgo.userservice.domain.port.repository.UserReadRepository;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUserHandlerTest {

    @Mock
    private UserReadRepository userReadRepository;
    
    private GetUserHandler getUserHandler;
    
    @BeforeEach
    void setUp() {
        getUserHandler = new GetUserHandler(userReadRepository);
    }
    
    @Test
    @DisplayName("Should get user successfully")
    void shouldGetUserSuccessfully() {
        // Given
        UserId userId = UserId.generate();
        User mockUser = createMockUser(userId);
        
        when(userReadRepository.findById(userId))
            .thenReturn(Optional.of(mockUser));
        
        // When
        User result = getUserHandler.handle(userId);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(userId);
        assertThat(result.getEmail().getValue()).isEqualTo("test@example.com");
        assertThat(result.getProfile().getFirstName()).isEqualTo("John");
        assertThat(result.getProfile().getLastName()).isEqualTo("Doe");
        assertThat(result.getStatus().getValue()).isEqualTo("ACTIVE");
        assertThat(result.getRoles()).containsExactly(Role.USER);
        
        verify(userReadRepository).findById(userId);
    }
    
    @Test
    @DisplayName("Should throw exception when user not found")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        UserId userId = UserId.generate();
        
        when(userReadRepository.findById(userId))
            .thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> getUserHandler.handle(userId))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found: " + userId.getValue());
        
        verify(userReadRepository).findById(userId);
    }
    
    @Test
    @DisplayName("Should handle null user id")
    void shouldHandleNullUserId() {
        // When & Then
        assertThatThrownBy(() -> getUserHandler.handle(null))
            .isInstanceOf(NullPointerException.class);
        
        verify(userReadRepository, never()).findById(any());
    }
    
    private User createMockUser(UserId userId) {
        User user = mock(User.class);
        UserProfile profile = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .avatarUrl(null)
            .phoneNumber(null)
            .timezone("UTC")
            .build();
        
        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn(com.taskgo.userservice.domain.model.Email.of("test@example.com"));
        when(user.getProfile()).thenReturn(profile);
        when(user.getStatus()).thenReturn(UserStatus.ACTIVE);
        when(user.getRoles()).thenReturn(java.util.List.of(Role.USER));
        when(user.getCreatedAt()).thenReturn(LocalDateTime.now());
        when(user.getUpdatedAt()).thenReturn(LocalDateTime.now());
        
        return user;
    }
}