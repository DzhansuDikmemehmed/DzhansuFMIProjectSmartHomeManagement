package org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator.ValidIpAddressValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom validation annotation for validating IPv4 addresses.
 * <p>
 * Can be applied to fields of type {@link String} representing an IP address.
 * This annotation ensures that the annotated string is a valid IP address format.
 * </p>
 * <p>
 * It is validated by the {@link ValidIpAddressValidator} class.
 * </p>
 *
 * <pre>
 * Example usage:
 * {@code
 * public class DeviceDTO {
 *     @ValidIpAddress
 *     private String ipAddress;
 * }
 * }
 * </pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Constraint(validatedBy = ValidIpAddressValidator.class)
public @interface ValidIpAddress {
    String message() default "Ip address must be valid.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
