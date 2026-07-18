package org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidPasswordValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to validate that a password meets defined security requirements.
 * <p>
 * This annotation can be applied to {@code String} fields representing user passwords.
 * The validation logic is implemented in {@link ValidPasswordValidator}.
 * <p>
 * Example usage:
 * <pre>
 * &#64;ValidPassword
 * private String password;
 * </pre>
 * <p>
 * Default validation rules enforced by {@link ValidPasswordValidator} include:
 * <ul>
 *     <li>At least one uppercase letter</li>
 *     <li>At least one lowercase letter</li>
 *     <li>At least one digit</li>
 *     <li>At least one special character (e.g., !@#$%^&*())</li>
 *     <li>Minimum length of 8 characters</li>
 * </ul>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = ValidPasswordValidator.class)
public @interface ValidPassword {
    String message() default "Password must be valid.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
