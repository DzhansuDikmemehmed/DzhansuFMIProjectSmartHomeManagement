package org.fmi.SmartHomeDeviceManagementSystem.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Represents a physical location within the smart home management system.
 * <p>
 * This entity is used to organize and manage devices based on their installation
 * sites and supports persistence in the database.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "locations")
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID locationId;

    @Column(nullable = false)
    @NotNull
    private String name;

    private Integer floor;

    private String building;

    private String coordinates;
}
