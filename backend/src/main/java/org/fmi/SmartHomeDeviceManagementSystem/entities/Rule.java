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
 * Represents an automation rule within the Smart Home Device Management System.
 * <p>
 * Each Rule can be active or inactive, and defines conditions under which
 * certain actions are triggered on associated devices or device groups.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "rules")
public class Rule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 100, nullable = false)
    @NotNull
    @Size(max = 100, message = "Name must be at most 100 characters.")
    private String name;

    @Column(length = 500)
    @Size(min = 30, max = 500, message = "Description must be between 30 and 500 characters.")
    private String description;

    @Column(nullable = false)
    @NotNull
    private boolean isActive;

    @ManyToMany
    @JoinTable(name = "rules_devices",
            joinColumns = @JoinColumn(name = "rule_id"),
            inverseJoinColumns = @JoinColumn(name = "device_id"))
    private List<Device> devices = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "rules_deviceGroups",
            joinColumns = @JoinColumn(name = "rule_id"),
            inverseJoinColumns = @JoinColumn(name = "device_groups_id"))
    private List<DeviceGroup> deviceGroups = new ArrayList<>();

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Action> actions = new ArrayList<>();

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Condition> conditions = new ArrayList<>();
}
