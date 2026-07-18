package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Location;

/**
 * Exception thrown when a {@link Location}
 * with a specified ID is not found in the system.
 * <p>
 * This typically occurs when attempting to access, update, or delete a location
 * that does not exist in the database.
 * </p>
 */
public class LocationNotFoundException extends RuntimeException{
    public LocationNotFoundException(String message) {
        super(message);
    }
}
