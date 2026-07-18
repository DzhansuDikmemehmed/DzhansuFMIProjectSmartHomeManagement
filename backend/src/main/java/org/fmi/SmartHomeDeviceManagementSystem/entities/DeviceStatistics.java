package org.fmi.SmartHomeDeviceManagementSystem.entities;

import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents statistical data collected from a device.
 * <p>
 * This entity captures information about device operations over time,
 * such as activity logs, energy usage, and runtime behavior.
 * It is used for monitoring, analysis, and reporting within the smart
 * home management system.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "device_statistics")
public class DeviceStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "device_id")
    private Device device;

    private LocalDateTime timestamp;

    @PositiveOrZero
    private Double energyConsumption;

    @Enumerated(EnumType.STRING)
    private OperationType operationType;

    private Duration runtime;
}
