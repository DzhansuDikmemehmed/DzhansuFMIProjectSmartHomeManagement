package org.fmi.SmartHomeDeviceManagementSystem.services.exceptions;


/**
 * Exception thrown when a {@link org.fmi.SmartHomeDeviceManagementSystem.entities.Rule}
 * with a specified ID is not found in the system.
 * <p>
 * Typically thrown when attempting to access, update, activate, deactivate,
 * or delete a rule that does not exist.
 * </p>
 */
public class RuleNotFoundException extends RuntimeException {
    public RuleNotFoundException(String message) {
        super(message);
    }
}
