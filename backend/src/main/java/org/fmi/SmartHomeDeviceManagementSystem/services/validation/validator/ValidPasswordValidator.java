package org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidPassword;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validator for the {@link ValidPassword} annotation.
 * <p>
 * This class implements {@link ConstraintValidator} to enforce password security rules.
 * It validates that a password:
 * <ul>
 *     <li>Contains at least one digit</li>
 *     <li>Contains at least one lowercase letter</li>
 *     <li>Contains at least one uppercase letter</li>
 *     <li>Contains at least one special character from !@#$%^&*()</li>
 *     <li>Has a minimum length of 8 characters</li>
 * </ul>
 * <p>
 * A null or blank password is considered invalid.
 * <p>
 * Example usage:
 * <pre>
 * &#64;ValidPassword
 * private String password;
 * </pre>
 */
public class ValidPasswordValidator implements ConstraintValidator<ValidPassword, String> {

    private static final String PASSWORD = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()]).{8,}$";
    private final Pattern PASSWORD_PATTERN = Pattern.compile(PASSWORD);

    @Override
    public void initialize(ValidPassword constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {

        if (password == null || password.isBlank()){
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}
