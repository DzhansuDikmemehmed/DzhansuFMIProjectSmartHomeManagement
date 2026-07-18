package org.fmi.SmartHomeDeviceManagementSystem.validation;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidPasswordValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ValidPasswordValidatorTest {

    private ValidPasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ValidPasswordValidator();
    }

    @Test
    void testIsValid_shouldReturnTrue_whenIsValid() {
        //Given
        String password = "Dzhansu_!1";

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isTrue();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenPasswordIsTooShort() {
        //Given
        String password = "Dzh_1!";

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenPasswordMissingUppercase() {
        //Given
        String password = "dzhansu_1!";

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenPasswordMissingLowerCase() {
        //Given
        String password = "DZHANSU_1!";

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenPasswordMissingDigits() {
        //Given
        String password = "DZHANSU_a!";

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenPasswordMissingSpecialChar() {
        //Given
        String password = "DZHANSU_11";

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenPasswordIsBlank() {
        //Given
        String password = "   ";

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isFalse();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenPasswordIsNull() {
        //Given
        String password = null;

        //When
        boolean isValid = validator.isValid(password, null);

        //Then
        assertThat(isValid).isFalse();
    }
}
