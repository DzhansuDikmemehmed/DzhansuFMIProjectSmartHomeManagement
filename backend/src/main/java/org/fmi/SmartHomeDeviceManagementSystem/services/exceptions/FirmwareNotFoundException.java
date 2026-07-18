package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

public class FirmwareNotFoundException extends RuntimeException {
    public FirmwareNotFoundException(String message) {
        super(message);
    }
}
