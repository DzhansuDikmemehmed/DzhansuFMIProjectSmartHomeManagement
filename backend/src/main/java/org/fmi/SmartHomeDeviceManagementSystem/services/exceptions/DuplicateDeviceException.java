package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

/**
 * Exception thrown when an attempt is made to create or register a device
 * that already exists in the system.
 * <p>
 * This typically occurs when a device with the same MAC address or IP address
 * already exists in the database.
 * </p>
 */
public class DuplicateDeviceException extends RuntimeException{
    public DuplicateDeviceException(String message) {
        super(message);
    }
}
