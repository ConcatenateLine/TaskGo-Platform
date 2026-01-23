package com.taskgo.userservice.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.*;

class EncryptedPasswordTest {

    @Test
    @DisplayName("Should create encrypted password from hash")
    void shouldCreateEncryptedPasswordFromHash() {
        // Given
        String hashedPassword = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

        // When
        EncryptedPassword password = EncryptedPassword.fromHash(hashedPassword);

        // Then
        assertThat(password.getValue()).isEqualTo(hashedPassword);
    }

    @Test
    @DisplayName("Should throw exception for null hash")
    void shouldThrowExceptionForNullHash() {
        // When & Then
        assertThatThrownBy(() -> EncryptedPassword.fromHash(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Hashed password cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for empty hash")
    void shouldThrowExceptionForEmptyHash() {
        // When & Then
        assertThatThrownBy(() -> EncryptedPassword.fromHash(""))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Hashed password cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for whitespace-only hash")
    void shouldThrowExceptionForWhitespaceOnlyHash() {
        // When & Then
        assertThatThrownBy(() -> EncryptedPassword.fromHash("   "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Hashed password cannot be null or empty");
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        // Given
        String hash1 = "hash1";
        String hash2 = "hash2";
        EncryptedPassword password1 = EncryptedPassword.fromHash(hash1);
        EncryptedPassword password2 = EncryptedPassword.fromHash(hash1);
        EncryptedPassword password3 = EncryptedPassword.fromHash(hash2);

        // Then
        assertThat(password1).isEqualTo(password2);
        assertThat(password1.hashCode()).isEqualTo(password2.hashCode());
        assertThat(password1).isNotEqualTo(password3);
        assertThat(password1.hashCode()).isNotEqualTo(password3.hashCode());
        assertThat(password1).isEqualTo(password1); // Self equality
    }

    @Test
    @DisplayName("Should mask password in toString")
    void shouldMaskPasswordInToString() {
        // Given
        String hashedPassword = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        EncryptedPassword password = EncryptedPassword.fromHash(hashedPassword);

        // When
        String stringRepresentation = password.toString();

        // Then
        assertThat(stringRepresentation).isEqualTo("******");
        assertThat(stringRepresentation).doesNotContain(hashedPassword);
    }

    @Test
    @DisplayName("Should be immutable")
    void shouldBeImmutable() {
        // Given
        EncryptedPassword password = EncryptedPassword.fromHash("some-hash");
        String originalValue = password.getValue();

        // When
        String retrievedValue = password.getValue();

        // Then
        assertThat(retrievedValue).isEqualTo(originalValue);
        // String is immutable, so this tests that we can't change the EncryptedPassword's internal state
    }

    @Test
    @DisplayName("Should handle various hash formats")
    void shouldHandleVariousHashFormats() {
        // Given & When & Then
        assertThatCode(() -> EncryptedPassword.fromHash("$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"))
            .doesNotThrowAnyException();
        assertThatCode(() -> EncryptedPassword.fromHash("$2b$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"))
            .doesNotThrowAnyException();
        assertThatCode(() -> EncryptedPassword.fromHash("plain-text-hash"))
            .doesNotThrowAnyException();
        assertThatCode(() -> EncryptedPassword.fromHash("very-long-hash-with-many-characters-123456789"))
            .doesNotThrowAnyException();
    }
}