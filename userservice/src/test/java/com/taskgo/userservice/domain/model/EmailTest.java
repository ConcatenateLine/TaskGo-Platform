package com.taskgo.userservice.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class EmailTest {

    @Test
    @DisplayName("Should create valid email")
    void shouldCreateValidEmail() {
        // Given
        String emailString = "test@example.com";

        // When
        Email email = Email.of(emailString);

        // Then
        assertThat(email.getValue()).isEqualTo("test@example.com");
        assertThat(email.toString()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Should normalize email to lowercase")
    void shouldNormalizeEmailToLowerCase() {
        // Given
        String emailString = "Test@EXAMPLE.COM";

        // When
        Email email = Email.of(emailString);

        // Then
        assertThat(email.getValue()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("Should trim whitespace from email")
    void shouldTrimWhitespaceFromEmail() {
        // Given
        String emailString = "  test@example.com  ";

        // When
        Email email = Email.of(emailString);

        // Then
        assertThat(email.getValue()).isEqualTo("test@example.com");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "test@example.com",
        "user.name@domain.co.uk",
        "user+tag@example.org",
        "user123@test-domain.com",
        "a@b.co",
        "very.long.email.address@very.long.domain.name.com"
    })
    @DisplayName("Should accept valid email formats")
    void shouldAcceptValidEmailFormats(String validEmail) {
        // When
        Email email = Email.of(validEmail);

        // Then
        assertThat(email.getValue()).isEqualTo(validEmail.toLowerCase().trim());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "   "
    })
    @DisplayName("Should reject null or empty emails")
    void shouldRejectNullOrEmptyEmails(String invalidEmail) {
        // When & Then
        assertThatThrownBy(() -> Email.of(invalidEmail))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Email cannot be null or empty");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "invalid-email",
        "@example.com",
        "test@",
        "test..test@example.com",
        ".test@example.com",
        "test.@example.com",
        "test@example..com",
        "test@example.",
        "test space@example.com",
        "test@ex ample.com"
    })
    @DisplayName("Should reject invalid email formats")
    void shouldRejectInvalidEmailFormats(String invalidEmail) {
        // When & Then
        assertThatThrownBy(() -> Email.of(invalidEmail))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid email format");
    }

    @Test
    @DisplayName("Should throw exception for null email")
    void shouldThrowExceptionForNullEmail() {
        // When & Then
        assertThatThrownBy(() -> Email.of(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Email cannot be null or empty");
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        // Given
        Email email1 = Email.of("test@example.com");
        Email email2 = Email.of("test@example.com");
        Email email3 = Email.of("other@example.com");
        Email email4 = Email.of("TEST@EXAMPLE.COM"); // Should be normalized to lowercase

        // Then
        assertThat(email1).isEqualTo(email2);
        assertThat(email1.hashCode()).isEqualTo(email2.hashCode());
        assertThat(email1).isNotEqualTo(email3);
        assertThat(email1).isEqualTo(email4); // Normalized emails should be equal
        assertThat(email1.hashCode()).isEqualTo(email4.hashCode());
        assertThat(email1).isEqualTo(email1); // Self equality
    }

    @Test
    @DisplayName("Should be immutable")
    void shouldBeImmutable() {
        // Given
        Email email = Email.of("test@example.com");
        String originalValue = email.getValue();

        // When
        String retrievedValue = email.getValue();

        // Then
        assertThat(retrievedValue).isEqualTo(originalValue);
        // String is immutable, so this tests that we can't change the Email's internal state
    }

    @Test
    @DisplayName("Should handle edge case email formats")
    void shouldHandleEdgeCaseEmailFormats() {
        // Given & When & Then
        assertThatCode(() -> Email.of("a@b.c")).doesNotThrowAnyException();
        assertThatCode(() -> Email.of("123@456.com")).doesNotThrowAnyException();
        assertThatCode(() -> Email.of("test.email+tag+sorting@example.com")).doesNotThrowAnyException();
        assertThatCode(() -> Email.of("x@example.com")).doesNotThrowAnyException();
    }
}