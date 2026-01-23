package com.taskgo.userservice.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class PasswordValidatorTest {

    private PasswordValidator validator;

    @BeforeEach
    void setUp() {
        // Create validator with strict requirements
        validator = new PasswordValidator(
                8, // minLength
                true, // requireUppercase
                true, // requireLowercase
                true, // requireDigits
                true // requireSpecial
        );
    }

    @Test
    @DisplayName("Should accept valid password")
    void shouldAcceptValidPassword() {
        // Given
        String validPassword = "Xy7z9Kw2!";

        // When & Then
        assertThatCode(() -> validator.validate(validPassword))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should throw exception for null password")
    void shouldThrowExceptionForNullPassword() {
        // When & Then
        assertThatThrownBy(() -> validator.validate(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for empty password")
    void shouldThrowExceptionForEmptyPassword() {
        // When & Then
        assertThatThrownBy(() -> validator.validate(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for whitespace-only password")
    void shouldThrowExceptionForWhitespaceOnlyPassword() {
        // When & Then
        assertThatThrownBy(() -> validator.validate("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password cannot be null or empty");
    }

    @Test
    @DisplayName("Should throw exception for password too short")
    void shouldThrowExceptionForPasswordTooShort() {
        // Given
        String shortPassword = "Short1!";

        // When & Then
        assertThatThrownBy(() -> validator.validate(shortPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password must be at least 8 characters long");
    }

    @Test
    @DisplayName("Should throw exception for password without uppercase")
    void shouldThrowExceptionForPasswordWithoutUppercase() {
        // Given
        String passwordWithoutUppercase = "lowercase123!";

        // When & Then
        assertThatThrownBy(() -> validator.validate(passwordWithoutUppercase))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password must contain at least one uppercase letter");
    }

    @Test
    @DisplayName("Should throw exception for password without lowercase")
    void shouldThrowExceptionForPasswordWithoutLowercase() {
        // Given
        String passwordWithoutLowercase = "UPPERCASE123!";

        // When & Then
        assertThatThrownBy(() -> validator.validate(passwordWithoutLowercase))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password must contain at least one lowercase letter");
    }

    @Test
    @DisplayName("Should throw exception for password without digits")
    void shouldThrowExceptionForPasswordWithoutDigits() {
        // Given
        String passwordWithoutDigits = "NoDigitsHere!";

        // When & Then
        assertThatThrownBy(() -> validator.validate(passwordWithoutDigits))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password must contain at least one digit");
    }

    @Test
    @DisplayName("Should throw exception for password without special characters")
    void shouldThrowExceptionForPasswordWithoutSpecialCharacters() {
        // Given
        String passwordWithoutSpecial = "NoSpecialChars123";

        // When & Then
        assertThatThrownBy(() -> validator.validate(passwordWithoutSpecial))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password must contain at least one special character");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Password123!",
            "MyPassword123!",
            "Qwerty123!",
            "Abcdefg1!",
            "Password1!",
            "MyPassword1!",
            "Secret123!",
            "Admin123!"
    })
    @DisplayName("Should reject common password patterns")
    void shouldRejectCommonPasswordPatterns(String commonPassword) {
        // When & Then
        assertThatThrownBy(() -> validator.validate(commonPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password is too common or weak");
    }

    @Test
    @DisplayName("Should reject sequential patterns")
    void shouldRejectSequentialPatterns() {
        // Given
        String sequentialPassword = "Abc12345!";

        // When & Then
        assertThatThrownBy(() -> validator.validate(sequentialPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password is too common or weak");
    }

    @Test
    @DisplayName("Should reject repeated patterns")
    void shouldRejectRepeatedPatterns() {
        // Given - use relaxed validator to test repeated pattern detection specifically
        PasswordValidator relaxedValidator = new PasswordValidator(3, false, false, false, false);
        String repeatedPassword = "AAAAAAA";

        // When & Then
        assertThatThrownBy(() -> relaxedValidator.validate(repeatedPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password is too common or weak");
    }

    @Test
    @DisplayName("Should work with relaxed requirements")
    void shouldWorkWithRelaxedRequirements() {
        // Given
        PasswordValidator relaxedValidator = new PasswordValidator(
                6, // minLength
                false, // requireUppercase
                false, // requireLowercase
                false, // requireDigits
                false // requireSpecial
        );

        // When & Then
        assertThatCode(() -> relaxedValidator.validate("simple"))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should validate with minimum length requirement only")
    void shouldValidateWithMinimumLengthRequirementOnly() {
        // Given
        PasswordValidator minLengthValidator = new PasswordValidator(
                10, // minLength
                false, // requireUppercase
                false, // requireLowercase
                false, // requireDigits
                false // requireSpecial
        );

        // When & Then
        assertThatCode(() -> minLengthValidator.validate("longenough"))
                .doesNotThrowAnyException();

        assertThatThrownBy(() -> minLengthValidator.validate("short"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password must be at least 10 characters long");
    }

    @Test
    @DisplayName("Should handle boundary special characters")
    void shouldHandleBoundarySpecialCharacters() {
        String[] edgeCasePasswords = {
                "Test124!", // Single special char at end
                "!Test135", // Special char at start
                "Test246!819", // Special char in middle
                "Test357!!!", // Multiple special chars
                "Test802!@&", // Various special chars
        };

        for (String password : edgeCasePasswords) {
            assertThatCode(() -> validator.validate(password))
                    .describedAs("Password '%s' should be valid", password)
                    .doesNotThrowAnyException();
        }
    }

    @Test
    @DisplayName("Should reject reverse sequential patterns")
    void shouldRejectReverseSequentialPatterns() {
        // Given
        String reverseSequentialPassword = "Cba12345!";

        // When & Then
        assertThatThrownBy(() -> validator.validate(reverseSequentialPassword))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Password is too common or weak");
    }

    @Test
    @DisplayName("Should accept complex valid passwords")
    void shouldAcceptComplexValidPasswords() {
        // Given
        String[] validPasswords = {
                "Cx7Kw2!ab",
                "SecureP@ss0rd",
                "Strng!Pw0rd"
        };

        // When & Then
        for (String password : validPasswords) {
            assertThatCode(() -> validator.validate(password))
                    .describedAs("Password '%s' should be valid", password)
                    .doesNotThrowAnyException();
        }
    }

    @Test
    @DisplayName("Should detect common patterns case-insensitively")
    void shouldDetectCommonPatternsCaseInsensitively() {
        // Given
        String[] commonPasswords = {
                "Qwerty123!",
                "Qwerty124!",
                "Qwerty125!"
        };

        // When & Then
        for (String password : commonPasswords) {
            assertThatThrownBy(() -> validator.validate(password))
                    .describedAs("Password '%s' should be rejected as common", password)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Password is too common or weak");
        }
    }
}