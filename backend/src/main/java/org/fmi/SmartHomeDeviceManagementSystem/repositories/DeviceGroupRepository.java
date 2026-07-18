package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceGroupRepository extends JpaRepository<DeviceGroup, UUID> {
    List<DeviceGroup> findByDevicesContaining(Device device);

    @Query("SELECT d FROM DeviceGroup dg JOIN dg.devices d WHERE dg.name=:groupName")
    List<Device> findDevicesByGroupName(@Param("groupName") String groupName);

    Optional<DeviceGroup> findByName(String name);
}
