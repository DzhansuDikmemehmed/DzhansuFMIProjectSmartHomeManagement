package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

/**
 * Exception thrown when an attempt is made to create or register a device group
 * that already exists in the system.
 * <p>
 * This typically occurs when a device group with the same name
 * already exists in the database.
 * </p>
 */
public class DuplicateDeviceGroupException extends RuntimeException {
    public DuplicateDeviceGroupException(String message) {
        super(message);
    }
}
