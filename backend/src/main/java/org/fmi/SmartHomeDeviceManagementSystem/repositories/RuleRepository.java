package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RuleRepository extends JpaRepository<Rule, UUID> {
}
