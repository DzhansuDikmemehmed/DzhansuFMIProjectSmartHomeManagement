package org.fmi.SmartHomeDeviceManagementSystem.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a group of devices within the smart home management system.
 * <p>
 * A DeviceGroup allows logical grouping of devices for easier management,
 * activation, or applying automation rules.
 * </p>
 * <p>
 */
@Getter
@Setter
@Entity
@Table(name = "device_groups")
public class DeviceGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    @NotNull
    private String name;

    @Column(length = 500)
    @Size(min = 30, max = 500)
    private String description;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private Location location;

    @ManyToMany
    @JoinTable(name = "device_group_devices",
            joinColumns = @JoinColumn(name = "device_group_id"),
            inverseJoinColumns = @JoinColumn(name = "device_id"))
    private List<Device> devices = new ArrayList<>();
}
