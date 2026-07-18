package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

/**
 * Exception thrown when an invalid status transition is attempted on a device.
 * <p>
 * For example, trying to switch a device from INACTIVE directly to MAINTENANCE
 * or any other unsupported state transition will trigger this exception.
 * </p>
 */
public class InvalidDeviceStatusException extends RuntimeException{
    public InvalidDeviceStatusException(String message) {
        super(message);
    }
}
