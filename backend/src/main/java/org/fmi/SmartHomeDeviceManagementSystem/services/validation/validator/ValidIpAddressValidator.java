package org.fmi.SmartHomeDeviceManagementSystem.services.validation.validator;

import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidIpAddress;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Validator class for the {@link ValidIpAddress} annotation.
 * <p>
 * This class checks whether a given {@link String} is a valid IPv4 address.
 * The IP address format is validated using a regular expression.
 * </p>
 * <p>
 * Null or blank values are considered valid (use {@link jakarta.validation.constraints.NotBlank}
 * to enforce non-empty values if needed).
 * </p>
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
@Component
public class ValidIpAddressValidator implements ConstraintValidator<ValidIpAddress, String> {

    private static final String IPV4_PATTERN =
            "^((25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)$";

    private final Pattern ipv4 = Pattern.compile(IPV4_PATTERN);

    @Override
    public void initialize(ValidIpAddress constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(String ipAddress, ConstraintValidatorContext context) {
        if (ipAddress == null || ipAddress.isBlank()) {
            return true;
        }
        return ipv4.matcher(ipAddress).matches();
    }
}
