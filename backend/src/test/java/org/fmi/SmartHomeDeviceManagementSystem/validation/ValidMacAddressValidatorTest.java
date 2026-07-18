package org.fmi.SmartHomeDeviceManagementSystem.validation;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidMacAddressValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ValidMacAddressValidatorTest {

    private ValidMacAddressValidator validMacAddressValidator;

    @BeforeEach
    void setUp(){
        validMacAddressValidator = new ValidMacAddressValidator();
    }

    @Test
    void testIsValid_shouldReturnTrue_whenIsValid(){
        //Given
        String firstMacAddress = "00:1A:2B:3C:4D:5E";
        String secondMacAddress = "AC:DE:48:00:11:22";

        //When
        boolean isValidFirstMacAddress = validMacAddressValidator.isValid(firstMacAddress, null);
        boolean isValidSecondMacAddress = validMacAddressValidator.isValid(secondMacAddress, null);

        //Then
        assertThat(isValidFirstMacAddress).isTrue();
        assertThat(isValidSecondMacAddress).isTrue();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenIsNotValid(){
        //Given
        String firstMacAddress = "00:1A:2B:3C:4D:5E:";
        String secondMacAddress = "00:1A:2B:3C:4D:!";

        //When
        boolean isValidFirstMacAddress = validMacAddressValidator.isValid(firstMacAddress, null);
        boolean isValidSecondMacAddress = validMacAddressValidator.isValid(secondMacAddress, null);

        //Then
        assertThat(isValidFirstMacAddress).isFalse();
        assertThat(isValidSecondMacAddress).isFalse();
    }

    @Test
    void testIsValid_shouldReturnTrue_whenMacAddressIsNullOrBlank(){
        //Given
        String nullMac = null;
        String emptyMac = "";
        String blankMac = "     ";

        //When
        boolean isValidNullMac = validMacAddressValidator.isValid(nullMac, null);
        boolean isValidEmptyMac = validMacAddressValidator.isValid(emptyMac, null);
        boolean isValidBlankMac = validMacAddressValidator.isValid(blankMac, null);

        //Then
        assertThat(isValidNullMac).isTrue();
        assertThat(isValidEmptyMac).isTrue();
        assertThat(isValidBlankMac).isTrue();
    }
}
