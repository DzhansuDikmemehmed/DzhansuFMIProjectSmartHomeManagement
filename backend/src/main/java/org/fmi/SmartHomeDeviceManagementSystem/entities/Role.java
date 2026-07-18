package org.fmi.SmartHomeDeviceManagementSystem.entities;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Represents a role assigned to a user in the Smart Home Device Management System.
 * <p>
 * Roles define the permissions and access levels of users within the system.
 * Each role has a unique identifier and a name. Typical roles include "USER" or "ADMIN".
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RoleType name;
}
