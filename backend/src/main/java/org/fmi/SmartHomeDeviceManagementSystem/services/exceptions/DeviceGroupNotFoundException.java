package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;

/**
 * Exception thrown when a {@link DeviceGroup}
 * with a specified ID is not found in the system.
 * <p>
 * Typically thrown when attempting to access, update, or delete a device group
 * that does not exist.
 * </p>
 */
public class DeviceGroupNotFoundException extends RuntimeException{
    public DeviceGroupNotFoundException(String message) {
        super(message);
    }
}
