package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceUsageStatisticsRepository extends JpaRepository<DeviceStatistics, UUID> {

    List<DeviceStatistics> findByDevice(Device device);
    List<DeviceStatistics> findAllByDeviceIn(List<Device> devices);
    List<DeviceStatistics> findByDeviceAndTimestampBetween(Device device, LocalDateTime start, LocalDateTime end);
    Optional<DeviceStatistics> findTopByDeviceOrderByTimestampDesc(Device device);
}
