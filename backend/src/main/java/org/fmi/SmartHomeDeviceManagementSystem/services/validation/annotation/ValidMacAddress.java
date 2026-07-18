package org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidMacAddressValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation for validating valid MAC addresses.
 * <p>
 *     Can be applied to fields of type {@link String} representing a Mac address.
 *     This annotation ensures that the annotated string is a valid MAC format.
 * </p>
 *<p>
 *     It is validated by {@link ValidMacAddressValidator} class.
 *</p>
 * <pre>
 *     Example usage:
 *     {@code
 * public class DeviceCreateDTO{
 *    @ValidMacAddress
 *    private String macAddress;
 *}
 *}
 * </pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = ValidMacAddressValidator.class)
public @interface ValidMacAddress {
    String message() default "Mac address must be valid.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
