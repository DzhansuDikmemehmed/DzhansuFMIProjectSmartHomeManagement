package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * This interface represents a repository for devices
 * <p>
 * It includes custom query methods for filtering devices by type, status, and last activity.
 * </p>
 */
@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    List<Device> findByDeviceType(DeviceType deviceType);

    List<Device> findByDeviceStatus(DeviceStatus deviceStatus);

    List<Device> findByLastActivityBefore(LocalDateTime dateTime);

    boolean existsByMacAddress(String macAddress);

    boolean existsByIpAddress(String ipAddress);

    Optional<Device> findByMacAddress(String macAddress);

    Optional<Device> findByIpAddress(String ipAddress);

    List<Device> findByDeviceStatusAndDeviceType(DeviceStatus deviceStatus, DeviceType deviceType);
}
