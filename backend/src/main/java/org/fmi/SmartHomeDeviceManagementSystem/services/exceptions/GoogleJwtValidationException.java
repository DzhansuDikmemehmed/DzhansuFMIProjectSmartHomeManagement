package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

public class GoogleJwtValidationException extends RuntimeException {
    public GoogleJwtValidationException(String message) {
        super(message);
    }
}
