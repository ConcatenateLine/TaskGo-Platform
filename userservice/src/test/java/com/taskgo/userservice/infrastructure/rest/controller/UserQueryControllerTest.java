package com.taskgo.userservice.infrastructure.rest.controller;

import com.taskgo.userservice.application.query.GetUserHandler;
import com.taskgo.userservice.application.query.ListUsersHandler;
import com.taskgo.userservice.domain.model.*;
import com.taskgo.userservice.domain.exception.UserNotFoundException;
import com.taskgo.userservice.infrastructure.rest.dto.response.UserResponse;
import com.taskgo.userservice.infrastructure.rest.mapper.UserRestMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Objects;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserQueryControllerTest.class)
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
class UserQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetUserHandler getUserHandler;

    @MockitoBean
    private ListUsersHandler listUsersHandler;

    @MockitoBean
    private UserRestMapper userRestMapper;

    private UserId userId;
    private User mockUser;

    @BeforeEach
    void setUp() {
        userId = UserId.generate();
        mockUser = createMockUser();
        
        when(userRestMapper.toResponse(any(User.class)))
            .thenReturn(new UserResponse(
                userId.getValue(),
                "test@example.com",
                "John",
                "Doe",
                null,
                null,
                "UTC",
                "ACTIVE",
                List.of("USER"),
                0L,
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now()
            ));
    }

    @Test
    @DisplayName("Should get user successfully")
    @WithMockUser(roles = {"USER"})
    void shouldGetUserSuccessfully() throws Exception {
        // Given
        when(getUserHandler.handle(any(UserId.class)))
            .thenReturn(mockUser);

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId.toString())
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.getValue().toString()))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(jsonPath("$.roles[0]").value("USER"));

        verify(getUserHandler).handle(userId);
    }

    @Test
    @DisplayName("Should return 404 when user not found")
    @WithMockUser(roles = {"USER"})
    void shouldReturnNotFoundWhenUserNotFound() throws Exception {
        // Given
        when(getUserHandler.handle(any(UserId.class)))
            .thenThrow(new UserNotFoundException("User not found"));

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId.toString())
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isNotFound());

        verify(getUserHandler).handle(userId);
    }

    @Test
    @DisplayName("Should return 400 for invalid user ID")
    @WithMockUser(roles = {"USER"})
    void shouldReturnBadRequestForInvalidUserId() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", "invalid-uuid")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isBadRequest());

        verify(getUserHandler, never()).handle(any());
    }

    @Test
    @DisplayName("Should list users successfully")
    @WithMockUser(roles = {"ADMIN"})
    @SuppressWarnings("null")
    void shouldListUsersSuccessfully() throws Exception {
        // Given
        Page<User> userPage = new PageImpl<>(List.of(mockUser));
        
        when(listUsersHandler.handle(eq(null), eq(null), eq(0), eq(10), eq("firstName"), eq("asc")))
            .thenReturn(userPage);

        // When & Then
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "10")
                .param("sort", "firstName")
                .param("direction", "asc")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(userId.getValue().toString()))
                .andExpect(jsonPath("$.content[0].email").value("test@example.com"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0));

        verify(listUsersHandler).handle(eq(null), eq(null), eq(0), eq(10), eq("firstName"), eq("asc"));
    }

    @Test
    @DisplayName("Should return 403 when non-admin tries to list users")
    @WithMockUser(roles = {"USER"})
    void shouldReturnForbiddenWhenNonAdminTriesToListUsers() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "10")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isForbidden());

        verify(listUsersHandler, never()).handle(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should handle empty user list")
    @WithMockUser(roles = {"ADMIN"})
    @SuppressWarnings("null")
    void shouldHandleEmptyUserList() throws Exception {
        // Given
        Page<User> emptyPage = new PageImpl<>(List.of());
        
        when(listUsersHandler.handle(eq(null), eq(null), eq(0), eq(10), any(), any()))
            .thenReturn(emptyPage);

        // When & Then
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "10")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));

        verify(listUsersHandler).handle(eq(null), eq(null), eq(0), eq(10), any(), any());
    }

    @Test
    @DisplayName("Should handle service unavailable for get user")
    @WithMockUser(roles = {"USER"})
    void shouldHandleServiceUnavailableForGetUser() throws Exception {
        // Given
        when(getUserHandler.handle(any(UserId.class)))
            .thenThrow(new RuntimeException("Service unavailable"));

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId.toString())
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("Should validate pagination parameters")
    @WithMockUser(roles = {"ADMIN"})
    void shouldValidatePaginationParameters() throws Exception {
        // When & Then - Test negative page
        mockMvc.perform(get("/api/v1/users")
                .param("page", "-1")
                .param("size", "10")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isBadRequest());

        // When & Then - Test negative size
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "-1")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isBadRequest());

        // When & Then - Test size too large
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "101")
                .contentType(Objects.requireNonNull(MediaType.APPLICATION_JSON)))
                .andExpect(status().isBadRequest());

        verify(listUsersHandler, never()).handle(any(), any(), any(), any(), any(), any());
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
