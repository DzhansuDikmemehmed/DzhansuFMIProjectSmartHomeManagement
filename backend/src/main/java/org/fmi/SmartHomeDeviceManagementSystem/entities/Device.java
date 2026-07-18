package org.fmi.SmartHomeDeviceManagementSystem.entities;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidIpAddress;
import org.fmi.SmartHomeDeviceManagementSystem.services.validation.annotation.ValidMacAddress;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

/**
 * Represents a device within the smart home management system.
 * <p>
 * This entity captures essential information about a device and its state
 * within the system. It is persisted in the database and can be managed
 * through repository operations.
 * </p>
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "devices")
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    @NotNull
    private String name;

    @Enumerated(EnumType.STRING)
    private DeviceType deviceType;

    @Column(nullable = false)
    @NotNull
    private String manufacturer;

    private LocalDate installationDate;

    @Enumerated(EnumType.STRING)
    private DeviceStatus deviceStatus;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private Location location;

    private String firmwareVersion;

    @Column(unique = true, nullable = false)
    @NotNull
    @ValidIpAddress
    private String ipAddress;

    @Column(unique = true)
    @ValidMacAddress
    private String macAddress;

    private LocalDateTime lastActivity;

    @ManyToMany(mappedBy = "devices")
    private List<DeviceGroup> deviceGroups = new ArrayList<>();
}
