package org.fmi.SmartHomeDeviceManagementSystem.validation;


import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidIpAddressValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ValidIpAddressValidatorTest {

    private ValidIpAddressValidator validIpAddressValidator;

    @BeforeEach
    void setUp(){
        validIpAddressValidator = new ValidIpAddressValidator();
    }

    @Test
    void testIsValid_shouldReturnTrue_whenIsValid(){
        //Given
        String firstIp = "192.168.1.1";
        String secondIp = "0.0.0.0";
        String thirdIp = "255.255.255.255";

        //When
        boolean isValidFirstIpAddress = validIpAddressValidator.isValid(firstIp, null);
        boolean isValidSecondIpAddress = validIpAddressValidator.isValid(secondIp, null);
        boolean isValidThirdIpAddress = validIpAddressValidator.isValid(thirdIp, null);

        //Then
        assertThat(isValidSecondIpAddress).isTrue();
        assertThat(isValidFirstIpAddress).isTrue();
        assertThat(isValidThirdIpAddress).isTrue();
    }

    @Test
    void testIsNotValid_shouldReturnFalse_whenIsNotValid(){
        //Given
        String firstIp = "256.0.0.1";
        String secondIp = "192.168.1.999";
        String thirdIp = "192.168.1";
        String fourthIp = "abc.def.ghi.jkl";

        //When
        boolean isValidFirstIp = validIpAddressValidator.isValid(firstIp, null);
        boolean isValidSecondIp = validIpAddressValidator.isValid(secondIp, null);
        boolean isValidThirdIp = validIpAddressValidator.isValid(thirdIp, null);
        boolean isValidFourthIp = validIpAddressValidator.isValid(fourthIp, null);

        //Then
        assertThat(isValidFirstIp).isFalse();
        assertThat(isValidSecondIp).isFalse();
        assertThat(isValidThirdIp).isFalse();
        assertThat(isValidFourthIp).isFalse();
    }

    @Test
    void testIsValid_shouldReturnTrue_whenIpAddressIsNullOrBlank(){
        //Given
        String nullIp = null;
        String emptyIp = "";
        String blankIp = "   ";

        //When
        boolean isValidNullIp = validIpAddressValidator.isValid(nullIp, null);
        boolean isValidEmptyIp = validIpAddressValidator.isValid(emptyIp, null);
        boolean isValidBlankIp = validIpAddressValidator.isValid(blankIp, null);

        //Then
        assertThat(isValidNullIp).isTrue();
        assertThat(isValidEmptyIp).isTrue();
        assertThat(isValidBlankIp).isTrue();
    }
}
