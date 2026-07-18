package org.fmi.SmartHomeDeviceManagementSystem.validation;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidPhoneValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ValidPhoneValidatorTest {

    private ValidPhoneValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ValidPhoneValidator();
    }

    @Test
    void testIsValid_shouldReturnTrue_whenIsValid() {
        //Given
        String firstPhoneNumber = "+359888765436";
        String secondPhoneNumber = "0891236789";

        //When
        boolean isValidFirstPhoneNumber = validator.isValid(firstPhoneNumber, null);
        boolean isValidSecondPhoneNumber = validator.isValid(secondPhoneNumber, null);

        //Then
        assertThat(isValidFirstPhoneNumber).isTrue();
        assertThat(isValidSecondPhoneNumber).isTrue();
    }


    @Test
    void testIsValid_shouldReturnFalse_whenIsLessTahTenDigits() {
        //Given
        String firstPhoneNumber = "+35988876536";
        String secondPhoneNumber = "089123679";

        //When
        boolean isValidFirstPhoneNumber = validator.isValid(firstPhoneNumber, null);
        boolean isValidSecondPhoneNumber = validator.isValid(secondPhoneNumber, null);

        //Then
        assertThat(isValidFirstPhoneNumber).isFalse();
        assertThat(isValidSecondPhoneNumber).isFalse();
    }

    @Test
    void testIsValid_shouldReturnFalse_whenHasInvalidSymbol() {
        //Given
        String firstPhoneNumber = "089123678!";

        //When
        boolean isValidFirstPhoneNumber = validator.isValid(firstPhoneNumber, null);

        //Then
        assertThat(isValidFirstPhoneNumber).isFalse();
    }

    @Test
    void testIsValid_shouldReturnFalse_whenIsBlank() {
        //Given
        String firstPhoneNumber = "   ";

        //When
        boolean isValidFirstPhoneNumber = validator.isValid(firstPhoneNumber, null);

        //Then
        assertThat(isValidFirstPhoneNumber).isFalse();
    }

    @Test
    void testIsValid_shouldReturnFalse_whenIsNull() {
        //Given
        String firstPhoneNumber = null;

        //When
        boolean isValidFirstPhoneNumber = validator.isValid(firstPhoneNumber, null);

        //Then
        assertThat(isValidFirstPhoneNumber).isFalse();
    }
}
