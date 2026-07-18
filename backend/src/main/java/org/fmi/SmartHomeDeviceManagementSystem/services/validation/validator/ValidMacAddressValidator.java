package org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidMacAddress;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Validator class for the {@link ValidMacAddress} annotation.
 * <p>
 * This class validates whether a given {@link String} is a valid MAC address.
 * A valid MAC address consists of 6 groups of two hexadecimal digits (0-9, A-F),
 * separated by colons (e.g., "00:1A:2B:3C:4D:5E").
 * </p>
 * <p>
 * Null or blank values are considered valid. To enforce non-empty values,
 * combine with {@link jakarta.validation.constraints.NotBlank}.
 * </p>
 * <pre>
 * Example usage:
 * {@code
 * public class DeviceDTO {
 *     @ValidMacAddress
 *     private String macAddress;
 * }
 * }
 * </pre>
 */
@Component
public class ValidMacAddressValidator implements ConstraintValidator<ValidMacAddress, String> {

    private static final String MAC_ADDRESS = "^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$";

    private final Pattern MAC_PATTERN = Pattern.compile(MAC_ADDRESS);

    @Override
    public void initialize(ValidMacAddress constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String macAddress, ConstraintValidatorContext context) {

        if (macAddress == null || macAddress.isBlank()){
            return true;
        }
        return MAC_PATTERN.matcher(macAddress).matches();
    }
}
