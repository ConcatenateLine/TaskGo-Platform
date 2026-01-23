package com.taskgo.userservice.infrastructure.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskgo.userservice.application.command.*;
import com.taskgo.userservice.domain.model.*;
import com.taskgo.userservice.domain.model.command.CreateUserCommand;
import com.taskgo.userservice.domain.model.command.UpdateUserCommand;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.infrastructure.rest.dto.request.*;
import com.taskgo.userservice.infrastructure.rest.dto.response.*;
import com.taskgo.userservice.infrastructure.rest.mapper.UserRestMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserCommandControllerTest.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.security.enabled=false",
    "spring.cache.type=none",
    "spring.rabbitmq.host=localhost",
    "spring.rabbitmq.port=5672",
    "spring.rabbitmq.username=guest",
    "spring.rabbitmq.password=guest"
})
class UserCommandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateUserHandler createUserHandler;

    @MockitoBean
    private AuthenticateUserHandler authenticateUserHandler;

    @MockitoBean
    private UpdateUserHandler updateUserHandler;

    @MockitoBean
    private ChangePasswordHandler changePasswordHandler;

    @MockitoBean
    private DeleteUserHandler deleteUserHandler;

    @MockitoBean
    private UserRestMapper userRestMapper;

    private UserId userId;
    private User mockUser;

    @BeforeEach
    void setUp() {
        userId = UserId.generate();
        mockUser = createMockUser();
        
        // Mock the mapper behavior
        when(userRestMapper.toCreateUserCommand(any(CreateUserRequest.class)))
            .thenReturn(new CreateUserCommand(
                Email.of("test@example.com"),
                EncryptedPassword.fromHash("$2a$10$securePassHash"),
                UserProfile.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .build()
            ));
        
        when(userRestMapper.toAuthenticationResponse(any(UserAuthenticated.class), any(String.class)))
            .thenReturn(new AuthenticationResponse(
                userId.getValue(),
                "test@example.com",
                List.of("USER"),
                "jwt-token-placeholder"
            ));
    }

    @Test
    @DisplayName("Should create user successfully")
    @SuppressWarnings("null")
    void shouldCreateUserSuccessfully() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest(
            "test@example.com",
            "SecurePass123!",
            "John",
            "Doe",
            null,
            null,
            null
        );

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(createUserHandler).handle(any(CreateUserCommand.class));
    }

    @Test
    @DisplayName("Should return 400 for invalid create user request")
    @SuppressWarnings("null")
    void shouldReturnBadRequestForInvalidCreateUserRequest() throws Exception {
        // Given
        CreateUserRequest invalidRequest = new CreateUserRequest(
            "invalid-email",
            "123", // too short
            "",
            "",
            null,
            null,
            null
        );

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());

        verify(createUserHandler, never()).handle(any());
    }

    @Test
    @DisplayName("Should authenticate user successfully")
    @SuppressWarnings("null")
    void shouldAuthenticateUserSuccessfully() throws Exception {
        // Given
        AuthenticateUserRequest request = new AuthenticateUserRequest(
            "test@example.com",
            "password123"
        );

        UserAuthenticated authenticated = new UserAuthenticated(
            userId,
            Email.of("test@example.com"),
            List.of(Role.USER)
        );

        when(authenticateUserHandler.handle(any(), any(), any(), any()))
            .thenReturn(authenticated);

        // When & Then
        mockMvc.perform(post("/api/v1/users/authenticate")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId.getValue().toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(jsonPath("$.token").value("jwt-token-placeholder"));

        verify(authenticateUserHandler).handle(eq("test@example.com"), eq("password123"), any(), any());
    }

    @Test
    @DisplayName("Should return 401 for invalid credentials")
    @SuppressWarnings("null")
    void shouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        // Given
        AuthenticateUserRequest request = new AuthenticateUserRequest(
            "test@example.com",
            "wrongpassword"
        );

        when(authenticateUserHandler.handle(any(), any(), any(), any()))
            .thenThrow(new RuntimeException("Invalid credentials"));

        // When & Then
        mockMvc.perform(post("/api/v1/users/authenticate")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should return 400 for invalid authenticate request")
    @SuppressWarnings("null")
    void shouldReturnBadRequestForInvalidAuthenticateRequest() throws Exception {
        // Given
        AuthenticateUserRequest invalidRequest = new AuthenticateUserRequest(
            "", // empty email
            ""  // empty password
        );

        // When & Then
        mockMvc.perform(post("/api/v1/users/authenticate")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());

        verify(authenticateUserHandler, never()).handle(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should update user successfully")
    @WithMockUser(roles = {"USER"})
    @SuppressWarnings("null")
    void shouldUpdateUserSuccessfully() throws Exception {
        // Given
        UpdateUserRequest request = new UpdateUserRequest(
            "UpdatedJohn",
            "UpdatedDoe",
            "https://example.com/new-avatar.jpg",
            "+1234567890",
            "America/New_York"
        );

        when(userRestMapper.toUpdateUserCommand(any(UpdateUserRequest.class)))
            .thenReturn(new UpdateUserCommand(
                UserProfile.builder()
                    .firstName("UpdatedJohn")
                    .lastName("UpdatedDoe")
                    .avatarUrl("https://example.com/new-avatar.jpg")
                    .phoneNumber("+1234567890")
                    .timezone("America/New_York")
                    .build()
            ));

        when(updateUserHandler.handle(any(UserId.class), any(UpdateUserCommand.class)))
            .thenReturn(mockUser);

        when(userRestMapper.toResponse(any(User.class)))
            .thenReturn(new UserResponse(
                userId.getValue(),
                "test@example.com",
                "UpdatedJohn",
                "UpdatedDoe",
                "https://example.com/new-avatar.jpg",
                "+1234567890",
                "America/New_York",
                "ACTIVE",
                List.of("USER"),
                1L,
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now()
            ));

        // When & Then
        mockMvc.perform(put("/api/v1/users/{id}", userId.toString())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.getValue().toString()))
                .andExpect(jsonPath("$.firstName").value("UpdatedJohn"))
                .andExpect(jsonPath("$.lastName").value("UpdatedDoe"));

        verify(updateUserHandler).handle(eq(userId), any(UpdateUserCommand.class));
    }

    @Test
    @DisplayName("Should return 404 when updating non-existent user")
    @WithMockUser(roles = {"USER"})
    @SuppressWarnings("null")
    void shouldReturnNotFoundWhenUpdatingNonExistentUser() throws Exception {
        // Given
        UpdateUserRequest request = new UpdateUserRequest(
            "John",
            "Doe",
            null,
            null,
            null
        );

        when(userRestMapper.toUpdateUserCommand(any(UpdateUserRequest.class)))
            .thenReturn(new UpdateUserCommand(
                UserProfile.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .build()
            ));

        when(updateUserHandler.handle(any(UserId.class), any(UpdateUserCommand.class)))
            .thenThrow(new UserNotFoundException("User not found"));

        // When & Then
        mockMvc.perform(put("/api/v1/users/{id}", userId.toString())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should delete user successfully")
    @WithMockUser(roles = {"ADMIN"})
    @SuppressWarnings("null")
    void shouldDeleteUserSuccessfully() throws Exception {
        // Given
        doNothing().when(deleteUserHandler).handle(any(UserId.class));

        // When & Then
        mockMvc.perform(delete("/api/v1/users/{id}", userId.toString())
                .with(csrf()))
                .andExpect(status().isNoContent());

        verify(deleteUserHandler).handle(userId);
    }

    @Test
    @DisplayName("Should return 403 when non-admin tries to delete user")
    @WithMockUser(roles = {"USER"})
    @SuppressWarnings("null")
    void shouldReturnForbiddenWhenNonAdminTriesToDeleteUser() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/v1/users/{id}", userId.toString())
                .with(csrf()))
                .andExpect(status().isForbidden());

        verify(deleteUserHandler, never()).handle(any());
    }

    @Test
    @DisplayName("Should handle service unavailable for create user")
    @SuppressWarnings("null")
    void shouldHandleServiceUnavailableForCreateUser() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest(
            "test@example.com",
            "SecurePass123!",
            "John",
            "Doe",
            null,
            null,
            null
        );

        doThrow(new RuntimeException("Service unavailable"))
            .when(createUserHandler).handle(any());

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }

    private User createMockUser() {
        return new User(
            userId,
            Email.of("test@example.com"),
            EncryptedPassword.fromHash("hashedPassword"),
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
}
