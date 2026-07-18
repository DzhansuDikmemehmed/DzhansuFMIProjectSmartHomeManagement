package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

public class PasswordNotMatchException extends RuntimeException {
    public PasswordNotMatchException(String message) {
        super(message);
    }
}
