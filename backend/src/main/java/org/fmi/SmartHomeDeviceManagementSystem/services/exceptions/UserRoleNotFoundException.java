package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

public class UserRoleNotFoundException extends RuntimeException {
    public UserRoleNotFoundException(String message) {
        super(message);
    }
}
