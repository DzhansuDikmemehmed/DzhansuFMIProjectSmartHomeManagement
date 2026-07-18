package org.fmi.SmartHomeDeviceManagementSystem.entities;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ActionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Represents an action that can be performed on a device or a device group
 * when a corresponding automation rule is triggered.
 * <p>
 * Each Action is associated with a single {@link Rule} and specifies the type
 * of action and its target.
 * </p>
 */
@Entity
@Table(name = "actions")
@Getter
@Setter
public class Action {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private ActionType actionType;

    /**
     * The target of the action.
     * This could be a device identifier, a group name,
     * or another reference depending on the action type.
     */
    @Column(nullable = false)
    @NotNull
    private String target;

    @ManyToOne
    @JoinColumn(name = "rule_id")
    private Rule rule;
}
