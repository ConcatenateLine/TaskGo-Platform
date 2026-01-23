package com.taskgo.userservice.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class RoleTest {

    @Test
    @DisplayName("Should have correct constant values")
    void shouldHaveCorrectConstantValues() {
        // Then
        assertThat(Role.USER.getValue()).isEqualTo("USER");
        assertThat(Role.ADMIN.getValue()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Should return correct boolean checks")
    void shouldReturnCorrectBooleanChecks() {
        // Then
        assertThat(Role.USER.isUser()).isTrue();
        assertThat(Role.USER.isAdmin()).isFalse();

        assertThat(Role.ADMIN.isUser()).isFalse();
        assertThat(Role.ADMIN.isAdmin()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"USER", "user", "User", "uSeR"})
    @DisplayName("Should create USER role from string")
    void shouldCreateUserRoleFromString(String input) {
        // When
        Role role = Role.fromString(input);

        // Then
        assertThat(role).isEqualTo(Role.USER);
        assertThat(role.getValue()).isEqualTo("USER");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "admin", "Admin", "AdMiN"})
    @DisplayName("Should create ADMIN role from string")
    void shouldCreateAdminRoleFromString(String input) {
        // When
        Role role = Role.fromString(input);

        // Then
        assertThat(role).isEqualTo(Role.ADMIN);
        assertThat(role.getValue()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Should throw exception for null input")
    void shouldThrowExceptionForNullInput() {
        // When & Then
        assertThatThrownBy(() -> Role.fromString((String) null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Role cannot be null");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "MANAGER", "MODERATOR", "SUPERADMIN", "GUEST"})
    @DisplayName("Should throw exception for invalid role strings")
    void shouldThrowExceptionForInvalidRoleStrings(String invalidRole) {
        // When & Then
        assertThatThrownBy(() -> Role.fromString(invalidRole))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Unknown role: " + invalidRole);
    }

    @Test
    @DisplayName("Should convert role to string")
    void shouldConvertRoleToString() {
        // When
        String userString = Role.fromString(Role.USER);
        String adminString = Role.fromString(Role.ADMIN);

        // Then
        assertThat(userString).isEqualTo("USER");
        assertThat(adminString).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Should return null when converting null role to string")
    void shouldReturnNullWhenConvertingNullRoleToString() {
        // When
        String result = Role.fromString((Role) null);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCodeCorrectly() {
        // Given
        Role user1 = Role.USER;
        Role user2 = Role.fromString("USER");
        Role admin = Role.ADMIN;

        // Then
        assertThat(user1).isEqualTo(user2);
        assertThat(user1.hashCode()).isEqualTo(user2.hashCode());
        assertThat(user1).isNotEqualTo(admin);
        assertThat(user1.hashCode()).isNotEqualTo(admin.hashCode());
        assertThat(user1).isEqualTo(user1); // Self equality
    }

    @Test
    @DisplayName("Should provide meaningful toString")
    void shouldProvideMeaningfulToString() {
        // When
        String userString = Role.USER.toString();
        String adminString = Role.ADMIN.toString();

        // Then
        assertThat(userString).isEqualTo("USER");
        assertThat(adminString).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Should be immutable")
    void shouldBeImmutable() {
        // Given
        Role role = Role.USER;
        String originalValue = role.getValue();

        // When
        String retrievedValue = role.getValue();

        // Then
        assertThat(retrievedValue).isEqualTo(originalValue);
        // Role is immutable - no setters available
    }

    @Test
    @DisplayName("Should maintain identity consistency")
    void shouldMaintainIdentityConsistency() {
        // Given
        Role user1 = Role.USER;
        Role user2 = Role.fromString("USER");
        Role user3 = Role.fromString("user");

        // Then
        assertThat(user1 == user2).isTrue(); // Same instance
        assertThat(user1 == user3).isTrue(); // Same instance due to flyweight pattern
        assertThat(user1).isSameAs(user2);
        assertThat(user1).isSameAs(user3);
    }

    @Test
    @DisplayName("Should handle role conversion edge cases")
    void shouldHandleRoleConversionEdgeCases() {
        // Given
        Role userRole = Role.USER;
        Role adminRole = Role.ADMIN;

        // When
        String userString = Role.fromString(userRole);
        String adminString = Role.fromString(adminRole);

        // Then
        assertThat(userString).isEqualTo("USER");
        assertThat(adminString).isEqualTo("ADMIN");
    }
}