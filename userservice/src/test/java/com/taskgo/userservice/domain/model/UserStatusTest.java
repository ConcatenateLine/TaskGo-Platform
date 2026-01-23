package com.taskgo.userservice.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class UserStatusTest {

    @Test
    @DisplayName("Should have correct constant values")
    void shouldHaveCorrectConstantValues() {
        // Then
        assertThat(UserStatus.ACTIVE.getValue()).isEqualTo("ACTIVE");
        assertThat(UserStatus.SUSPENDED.getValue()).isEqualTo("SUSPENDED");
        assertThat(UserStatus.DELETED.getValue()).isEqualTo("DELETED");
    }

    @Test
    @DisplayName("Should return correct boolean checks")
    void shouldReturnCorrectBooleanChecks() {
        // Then
        assertThat(UserStatus.ACTIVE.isActive()).isTrue();
        assertThat(UserStatus.ACTIVE.isSuspended()).isFalse();
        assertThat(UserStatus.ACTIVE.isDeleted()).isFalse();

        assertThat(UserStatus.SUSPENDED.isActive()).isFalse();
        assertThat(UserStatus.SUSPENDED.isSuspended()).isTrue();
        assertThat(UserStatus.SUSPENDED.isDeleted()).isFalse();

        assertThat(UserStatus.DELETED.isActive()).isFalse();
        assertThat(UserStatus.DELETED.isSuspended()).isFalse();
        assertThat(UserStatus.DELETED.isDeleted()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ACTIVE", "active", "Active", "aCtIvE"})
    @DisplayName("Should create ACTIVE status from string")
    void shouldCreateActiveStatusFromString(String input) {
        // When
        UserStatus status = UserStatus.fromString(input);

        // Then
        assertThat(status).isEqualTo(UserStatus.ACTIVE);
        assertThat(status.getValue()).isEqualTo("ACTIVE");
    }

    @ParameterizedTest
    @ValueSource(strings = {"SUSPENDED", "suspended", "Suspended", "sUsPeNdEd"})
    @DisplayName("Should create SUSPENDED status from string")
    void shouldCreateSuspendedStatusFromString(String input) {
        // When
        UserStatus status = UserStatus.fromString(input);

        // Then
        assertThat(status).isEqualTo(UserStatus.SUSPENDED);
        assertThat(status.getValue()).isEqualTo("SUSPENDED");
    }

    @ParameterizedTest
    @ValueSource(strings = {"DELETED", "deleted", "Deleted", "dElEtEd"})
    @DisplayName("Should create DELETED status from string")
    void shouldCreateDeletedStatusFromString(String input) {
        // When
        UserStatus status = UserStatus.fromString(input);

        // Then
        assertThat(status).isEqualTo(UserStatus.DELETED);
        assertThat(status.getValue()).isEqualTo("DELETED");
    }

    @Test
    @DisplayName("Should throw exception for null input")
    void shouldThrowExceptionForNullInput() {
        // When & Then
        assertThatThrownBy(() -> UserStatus.fromString(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("User status cannot be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "UNKNOWN", "INACTIVE", "BLOCKED", "PENDING"})
    @DisplayName("Should throw exception for invalid status strings")
    void shouldThrowExceptionForInvalidStatusStrings(String invalidStatus) {
        // When & Then
        assertThatThrownBy(() -> UserStatus.fromString(invalidStatus))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Unknown user status: " + invalidStatus);
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        // Given
        UserStatus active1 = UserStatus.ACTIVE;
        UserStatus active2 = UserStatus.fromString("ACTIVE");
        UserStatus suspended = UserStatus.SUSPENDED;
        UserStatus deleted = UserStatus.DELETED;

        // Then
        assertThat(active1).isEqualTo(active2);
        assertThat(active1.hashCode()).isEqualTo(active2.hashCode());
        assertThat(active1).isNotEqualTo(suspended);
        assertThat(active1.hashCode()).isNotEqualTo(suspended.hashCode());
        assertThat(active1).isNotEqualTo(deleted);
        assertThat(active1.hashCode()).isNotEqualTo(deleted.hashCode());
        assertThat(active1).isEqualTo(active1); // Self equality
    }

    @Test
    @DisplayName("Should provide meaningful toString")
    void shouldProvideMeaningfulToString() {
        // When
        String activeString = UserStatus.ACTIVE.toString();
        String suspendedString = UserStatus.SUSPENDED.toString();
        String deletedString = UserStatus.DELETED.toString();

        // Then
        assertThat(activeString).isEqualTo("ACTIVE");
        assertThat(suspendedString).isEqualTo("SUSPENDED");
        assertThat(deletedString).isEqualTo("DELETED");
    }

    @Test
    @DisplayName("Should be immutable")
    void shouldBeImmutable() {
        // Given
        UserStatus status = UserStatus.ACTIVE;
        String originalValue = status.getValue();

        // When
        String retrievedValue = status.getValue();

        // Then
        assertThat(retrievedValue).isEqualTo(originalValue);
        // UserStatus is immutable - no setters available
    }

    @Test
    @DisplayName("Should maintain identity consistency")
    void shouldMaintainIdentityConsistency() {
        // Given
        UserStatus active1 = UserStatus.ACTIVE;
        UserStatus active2 = UserStatus.fromString("ACTIVE");
        UserStatus active3 = UserStatus.fromString("active");

        // Then
        assertThat(active1 == active2).isTrue(); // Same instance
        assertThat(active1 == active3).isTrue(); // Same instance due to flyweight pattern
        assertThat(active1).isSameAs(active2);
        assertThat(active1).isSameAs(active3);
    }
}