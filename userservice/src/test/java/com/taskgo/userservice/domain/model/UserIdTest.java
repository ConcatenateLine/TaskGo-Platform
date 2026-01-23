package com.taskgo.userservice.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class UserIdTest {

    @Test
    @DisplayName("Should generate unique user IDs")
    void shouldGenerateUniqueUserIds() {
        // When
        UserId userId1 = UserId.generate();
        UserId userId2 = UserId.generate();

        // Then
        assertThat(userId1).isNotEqualTo(userId2);
        assertThat(userId1.getValue()).isNotEqualTo(userId2.getValue());
    }

    @Test
    @DisplayName("Should create UserId from string")
    void shouldCreateUserIdFromString() {
        // Given
        String uuidString = "123e4567-e89b-12d3-a456-426614174000";

        // When
        UserId userId = UserId.of(uuidString);

        // Then
        assertThat(userId.getValue()).isEqualTo(UUID.fromString(uuidString));
        assertThat(userId.toString()).isEqualTo(uuidString);
    }

    @Test
    @DisplayName("Should create UserId from UUID")
    @SuppressWarnings("null")
    void shouldCreateUserIdFromUUID() {
        // Given
        UUID uuid = UUID.randomUUID();

        // When
        UserId userId = UserId.of(uuid);

        // Then
        assertThat(userId.getValue()).isEqualTo(uuid);
    }

    @Test
    @DisplayName("Should throw exception for invalid string")
    void shouldThrowExceptionForInvalidString() {
        // Given
        String invalidUuid = "invalid-uuid";

        // When & Then
        assertThatThrownBy(() -> UserId.of(invalidUuid))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    @SuppressWarnings("null")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        // Given
        UUID uuid = UUID.randomUUID();
        UserId userId1 = UserId.of(uuid);
        UserId userId2 = UserId.of(uuid);
        UserId userId3 = UserId.generate();

        // Then
        assertThat(userId1).isEqualTo(userId2);
        assertThat(userId1.hashCode()).isEqualTo(userId2.hashCode());
        assertThat(userId1).isNotEqualTo(userId3);
        assertThat(userId1.hashCode()).isNotEqualTo(userId3.hashCode());
        assertThat(userId1).isEqualTo(userId1); // Self equality
    }

    @Test
    @DisplayName("Should be immutable")
    void shouldBeImmutable() {
        // Given
        UserId userId = UserId.generate();
        UUID originalValue = userId.getValue();

        // When
        UUID retrievedValue = userId.getValue();

        // Then
        assertThat(retrievedValue).isEqualTo(originalValue);
        // UUID itself is immutable, so this tests that we can't change the UserId's internal state
    }
}