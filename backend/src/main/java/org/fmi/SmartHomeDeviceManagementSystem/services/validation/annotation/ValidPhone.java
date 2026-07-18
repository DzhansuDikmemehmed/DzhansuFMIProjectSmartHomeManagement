package org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidPhoneValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to validate phone numbers.
 * <p>
 * This annotation can be applied to a {@link String} field representing a phone number.
 * It ensures that the phone number matches the expected pattern:
 * <ul>
 *     <li>Starts with +359 or 0</li>
 *     <li>Followed by 9 digits</li>
 * </ul>
 * <p>
 * Null or blank values are considered invalid.
 * <p>
 * Example usage:
 * <pre>
 * &#64;ValidPhone
 * private String phoneNumber;
 * </pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = ValidPhoneValidator.class)
public @interface ValidPhone {
    String message() default "Phone number must be valid.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
