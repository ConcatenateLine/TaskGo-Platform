package com.taskgo.userservice.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.cache.type=none",
    "spring.rabbitmq.host=localhost",
    "spring.rabbitmq.port=5672",
    "spring.rabbitmq.username=guest",
    "spring.rabbitmq.password=guest"
})
@Testcontainers
class UserControllerIntegrationTest {

    @Container
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @LocalServerPort
    private int port;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/v1/users";
    }

    @Test
    @DisplayName("Should create user successfully - integration test")
    void shouldCreateUserSuccessfully() {
        // Given
        Map<String, Object> userRequest = Map.of(
            "email", "test@example.com",
            "password", "SecurePass123!",
            "firstName", "John",
            "lastName", "Doe"
        );

        // When & Then
        ResponseEntity<String> response = restTemplate.postForEntity(
            getBaseUrl(), userRequest, String.class);
        
        assertEquals(201, response.getStatusCode().value());
    }

    @Test
    @DisplayName("Should authenticate user successfully - integration test")
    void shouldAuthenticateUserSuccessfully() {
        // First create a user
        Map<String, Object> createUserRequest = Map.of(
            "email", "auth@example.com",
            "password", "SecurePass123!",
            "firstName", "Auth",
            "lastName", "User"
        );

        ResponseEntity<String> createResponse = restTemplate.postForEntity(
            getBaseUrl(), createUserRequest, String.class);
        assertEquals(201, createResponse.getStatusCode().value());

        // Then authenticate
        Map<String, Object> authRequest = Map.of(
            "email", "auth@example.com",
            "password", "SecurePass123!"
        );
        
        ResponseEntity<String> authResponse = restTemplate.postForEntity(
            getBaseUrl() + "/authenticate", authRequest, String.class);
        
        assertEquals(200, authResponse.getStatusCode().value());
        assertNotNull(authResponse.getBody());
    }

    @Test
    @DisplayName("Should get user successfully - integration test")
    void shouldGetUserSuccessfully() {
        // First create a user
        Map<String, Object> createUserRequest = Map.of(
            "email", "get@example.com",
            "password", "SecurePass123!",
            "firstName", "Get",
            "lastName", "User"
        );

        ResponseEntity<String> createResponse = restTemplate.postForEntity(
            getBaseUrl(), createUserRequest, String.class);
        assertEquals(201, createResponse.getStatusCode().value());

        // Extract user ID from location header
        String location = createResponse.getHeaders().getFirst("Location");
        assertNotNull(location);
        String userId = location.substring(location.lastIndexOf('/') + 1);

        // Then get user
        ResponseEntity<String> getResponse = restTemplate.getForEntity(
            getBaseUrl() + "/" + userId, String.class);
        
        assertEquals(200, getResponse.getStatusCode().value());
        assertNotNull(getResponse.getBody());
    }

    @Test
    @DisplayName("Should handle validation errors - integration test")
    void shouldHandleValidationErrors() {
        // Given
        Map<String, Object> invalidRequest = Map.of(
            "email", "invalid-email",
            "password", "123"
        );

        // When & Then
        ResponseEntity<String> response = restTemplate.postForEntity(
            getBaseUrl(), invalidRequest, String.class);
        
        assertEquals(400, response.getStatusCode().value());
    }
}
