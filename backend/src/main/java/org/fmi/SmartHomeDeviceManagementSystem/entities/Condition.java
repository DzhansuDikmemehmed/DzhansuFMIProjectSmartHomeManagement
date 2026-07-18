package org.fmi.SmartHomeDeviceManagementSystem.entities;


import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ConditionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


import java.util.UUID;




/**
 * Represents a condition that must be satisfied for a {@link Rule} to be triggered.
 * <p>
 * Each Condition defines the type of condition (e.g., proximity, time, sensor state)
 * and any parameters required to evaluate it.
 * </p>
 */
@Entity
@Table(name = "conditions")
@Getter
@Setter
public class Condition {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private ConditionType conditionType;

    /**
     * The parameter for the condition, used to evaluate whether the condition is met.
     * <p>
     * Its meaning depends on the {@link #conditionType}:
     * <ul>
     *     <li>PROXIMITY: distance in meters (e.g., "5")</li>
     *     <li>TIME: specific time or time range (e.g., "18:00-20:00")</li>
     * </ul>
     * </p>
     */
    @Column(nullable = false, length = 50)
    @Size(max = 50, message = "Parameter must be at most 50 characters.")
    @NotNull
    private String parameter;

    @ManyToOne
    @JoinColumn(name = "rule_id")
    private Rule rule;
}
