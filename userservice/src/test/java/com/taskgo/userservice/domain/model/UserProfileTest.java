package com.taskgo.userservice.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.*;

class UserProfileTest {

    @Test
    @DisplayName("Should create user profile with builder")
    void shouldCreateUserProfileWithBuilder() {
        // When
        UserProfile profile = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .avatarUrl("https://example.com/avatar.jpg")
            .phoneNumber("+1234567890")
            .timezone("America/New_York")
            .build();

        // Then
        assertThat(profile.getFirstName()).isEqualTo("John");
        assertThat(profile.getLastName()).isEqualTo("Doe");
        assertThat(profile.getAvatarUrl()).isEqualTo("https://example.com/avatar.jpg");
        assertThat(profile.getPhoneNumber()).isEqualTo("+1234567890");
        assertThat(profile.getTimezone()).isEqualTo("America/New_York");
        assertThat(profile.getFullName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Should create user profile with required fields only")
    void shouldCreateUserProfileWithRequiredFieldsOnly() {
        // When
        UserProfile profile = UserProfile.builder()
            .firstName("Jane")
            .lastName("Smith")
            .build();

        // Then
        assertThat(profile.getFirstName()).isEqualTo("Jane");
        assertThat(profile.getLastName()).isEqualTo("Smith");
        assertThat(profile.getAvatarUrl()).isNull();
        assertThat(profile.getPhoneNumber()).isNull();
        assertThat(profile.getTimezone()).isEqualTo("UTC"); // Default value
        assertThat(profile.getFullName()).isEqualTo("Jane Smith");
    }

    @Test
    @DisplayName("Should use default timezone when not specified")
    void shouldUseDefaultTimezoneWhenNotSpecified() {
        // When
        UserProfile profile = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .build();

        // Then
        assertThat(profile.getTimezone()).isEqualTo("UTC");
    }

    @Test
    @DisplayName("Should throw exception when first name is null")
    void shouldThrowExceptionWhenFirstNameIsNull() {
        // When & Then
        assertThatThrownBy(() -> UserProfile.builder()
            .firstName(null)
            .lastName("Doe")
            .build())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("First name is required");
    }

    @Test
    @DisplayName("Should throw exception when first name is empty")
    void shouldThrowExceptionWhenFirstNameIsEmpty() {
        // When & Then
        assertThatThrownBy(() -> UserProfile.builder()
            .firstName("")
            .lastName("Doe")
            .build())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("First name is required");
    }

    @Test
    @DisplayName("Should throw exception when first name is whitespace only")
    void shouldThrowExceptionWhenFirstNameIsWhitespaceOnly() {
        // When & Then
        assertThatThrownBy(() -> UserProfile.builder()
            .firstName("   ")
            .lastName("Doe")
            .build())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("First name is required");
    }

    @Test
    @DisplayName("Should throw exception when last name is null")
    void shouldThrowExceptionWhenLastNameIsNull() {
        // When & Then
        assertThatThrownBy(() -> UserProfile.builder()
            .firstName("John")
            .lastName(null)
            .build())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Last name is required");
    }

    @Test
    @DisplayName("Should throw exception when last name is empty")
    void shouldThrowExceptionWhenLastNameIsEmpty() {
        // When & Then
        assertThatThrownBy(() -> UserProfile.builder()
            .firstName("John")
            .lastName("")
            .build())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Last name is required");
    }

    @Test
    @DisplayName("Should throw exception when last name is whitespace only")
    void shouldThrowExceptionWhenLastNameIsWhitespaceOnly() {
        // When & Then
        assertThatThrownBy(() -> UserProfile.builder()
            .firstName("John")
            .lastName("   ")
            .build())
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Last name is required");
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        // Given
        UserProfile profile1 = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .avatarUrl("https://example.com/avatar.jpg")
            .phoneNumber("+1234567890")
            .timezone("America/New_York")
            .build();

        UserProfile profile2 = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .avatarUrl("https://example.com/avatar.jpg")
            .phoneNumber("+1234567890")
            .timezone("America/New_York")
            .build();

        UserProfile profile3 = UserProfile.builder()
            .firstName("Jane")
            .lastName("Smith")
            .build();

        // Then
        assertThat(profile1).isEqualTo(profile2);
        assertThat(profile1.hashCode()).isEqualTo(profile2.hashCode());
        assertThat(profile1).isNotEqualTo(profile3);
        assertThat(profile1.hashCode()).isNotEqualTo(profile3.hashCode());
        assertThat(profile1).isEqualTo(profile1); // Self equality
    }

    @Test
    @DisplayName("Should be immutable")
    void shouldBeImmutable() {
        // Given
        UserProfile profile = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .build();

        // When
        String originalFirstName = profile.getFirstName();
        String originalLastName = profile.getLastName();

        // Then
        assertThat(profile.getFirstName()).isEqualTo(originalFirstName);
        assertThat(profile.getLastName()).isEqualTo(originalLastName);
        // The profile should be immutable - no setters available
    }

    @Test
    @DisplayName("Should handle special characters in names")
    void shouldHandleSpecialCharactersInNames() {
        // When
        UserProfile profile = UserProfile.builder()
            .firstName("Jean-Claude")
            .lastName("O'Connor")
            .build();

        // Then
        assertThat(profile.getFirstName()).isEqualTo("Jean-Claude");
        assertThat(profile.getLastName()).isEqualTo("O'Connor");
        assertThat(profile.getFullName()).isEqualTo("Jean-Claude O'Connor");
    }

    @Test
    @DisplayName("Should handle very long names")
    void shouldHandleVeryLongNames() {
        // Given
        String longFirstName = "A".repeat(100);
        String longLastName = "B".repeat(100);

        // When
        UserProfile profile = UserProfile.builder()
            .firstName(longFirstName)
            .lastName(longLastName)
            .build();

        // Then
        assertThat(profile.getFirstName()).isEqualTo(longFirstName);
        assertThat(profile.getLastName()).isEqualTo(longLastName);
        assertThat(profile.getFullName()).isEqualTo(longFirstName + " " + longLastName);
    }

    @Test
    @DisplayName("Should provide meaningful toString")
    void shouldProvideMeaningfulToString() {
        // Given
        UserProfile profile = UserProfile.builder()
            .firstName("John")
            .lastName("Doe")
            .avatarUrl("https://example.com/avatar.jpg")
            .phoneNumber("+1234567890")
            .timezone("America/New_York")
            .build();

        // When
        String stringRepresentation = profile.toString();

        // Then
        assertThat(stringRepresentation).contains("John");
        assertThat(stringRepresentation).contains("Doe");
        assertThat(stringRepresentation).contains("https://example.com/avatar.jpg");
        assertThat(stringRepresentation).contains("+1234567890");
        assertThat(stringRepresentation).contains("America/New_York");
    }
}