package com.taskgo.userservice.infrastructure.security;

import com.taskgo.userservice.infrastructure.security.configuration.TestSecurityConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ContextConfiguration(classes = TestSecurityConfiguration.class)
@SuppressWarnings("null")
class SecurityConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Should allow access to public endpoints")
    void shouldAllowAccessToPublicEndpoints() throws Exception {
        mockMvc.perform(post("/api/v1/users/authenticate")
                .contentType("application/json")
                .content("{\"email\":\"test@example.com\",\"password\":\"password\"}")
                .with(csrf()))
                .andExpect(status().isNotFound()); // 404 because handler not mocked, but 401 would be security issue

        mockMvc.perform(post("/api/v1/users")
                .contentType("application/json")
                .content("{\"email\":\"test@example.com\",\"password\":\"Password123!\",\"firstName\":\"John\",\"lastName\":\"Doe\"}")
                .with(csrf()))
                .andExpect(status().isNotFound()); // 404 because handler not mocked, but 401 would be security issue
    }

    @Test
    @DisplayName("Should protect authenticated endpoints")
    void shouldProtectAuthenticatedEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/users/some-id"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/v1/users/some-id")
                .contentType("application/json")
                .content("{\"firstName\":\"Updated\"}")
                .with(csrf()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/v1/users/some-id")
                .with(csrf()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should allow authenticated user to access user endpoints")
    @WithMockUser(roles = {"USER"})
    void shouldAllowAuthenticatedUserToAccessUserEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/users/some-id"))
                .andExpect(status().isNotFound()); // 404 because user not found, but 403 would be security issue

        mockMvc.perform(put("/api/v1/users/some-id")
                .contentType("application/json")
                .content("{\"firstName\":\"Updated\"}")
                .with(csrf()))
                .andExpect(status().isNotFound()); // 404 because user not found, but 403 would be security issue

        mockMvc.perform(post("/api/v1/users/change-password")
                .contentType("application/json")
                .content("{\"currentPassword\":\"old\",\"newPassword\":\"new\"}")
                .with(csrf()))
                .andExpect(status().isNotFound()); // 404 because user not found, but 403 would be security issue
    }

    @Test
    @DisplayName("Should require CSRF for state-changing operations")
    @WithMockUser(roles = {"USER"})
    void shouldRequireCsrfForStateChangingOperations() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                .contentType("application/json")
                .content("{\"email\":\"test@example.com\",\"password\":\"Password123!\",\"firstName\":\"John\",\"lastName\":\"Doe\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/v1/users/some-id")
                .contentType("application/json")
                .content("{\"firstName\":\"Updated\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/users/some-id"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/users/change-password")
                .contentType("application/json")
                .content("{\"currentPassword\":\"old\",\"newPassword\":\"new\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should allow admin to access admin endpoints")
    @WithMockUser(roles = {"ADMIN"})
    void shouldAllowAdminToAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isNotFound()); // 404 because no users, but 403 would be security issue

        mockMvc.perform(delete("/api/v1/users/some-id")
                .with(csrf()))
                .andExpect(status().isNotFound()); // 404 because user not found, but 403 would be security issue
    }

    @Test
    @DisplayName("Should deny non-admin access to admin endpoints")
    @WithMockUser(roles = {"USER"})
    void shouldDenyNonAdminAccessToAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/users/some-id")
                .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
