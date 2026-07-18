package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;

/**
 * Exception thrown when a {@link Device}
 * with a specified ID is not found in the system.
 */
public class DeviceNotFoundException extends RuntimeException{
    public DeviceNotFoundException(String message) {
        super(message);
    }
}
