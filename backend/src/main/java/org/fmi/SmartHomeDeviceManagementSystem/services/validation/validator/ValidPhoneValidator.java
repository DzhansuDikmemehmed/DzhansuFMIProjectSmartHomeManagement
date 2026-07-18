package org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidPhone;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for the {@link ValidPhone} annotation.
 * <p>
 * This class checks if a given phone number string is valid according to the following rules:
 * <ul>
 *     <li>The phone number must start with '+359' or '0'</li>
 *     <li>It must be followed by exactly 9 digits</li>
 * </ul>
 * <p>
 * Null or blank values are considered invalid.
 * <p>
 * Example usage with a field:
 * <pre>
 * &#64;ValidPhone
 * private String phoneNumber;
 * </pre>
 */
public class ValidPhoneValidator implements ConstraintValidator<ValidPhone, String> {

    private static final String PHONE_NUMBER  = "^(\\+359|0)\\d{9}$";
    private final Pattern PATTERN_PHONE_NUMBER = Pattern.compile(PHONE_NUMBER);

    @Override
    public void initialize(ValidPhone constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String phoneNumber, ConstraintValidatorContext context) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return false;
        }
        return PATTERN_PHONE_NUMBER.matcher(phoneNumber).matches();
    }
}
