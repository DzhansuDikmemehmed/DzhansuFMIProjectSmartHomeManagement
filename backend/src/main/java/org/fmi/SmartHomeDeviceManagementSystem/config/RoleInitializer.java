package org.fmi.SmartHomeDeviceManagementSystem.config;


import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType.ROLE_ADMIN;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType.ROLE_USER;


import org.fmi.SmartHomeDeviceManagementSystem.entities.Role;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;




/**
 * Initializes default roles in the system upon application startup.
 * <p>
 * This configuration class implements {@link CommandLineRunner}, so it runs automatically
 * when the Spring Boot application starts. It ensures that essential roles
 * (e.g., "USER" and "ADMIN") exist in the database.
 * </p>
 * <p>
 * Must run before {@link AdminInitializer}, which depends on {@code ROLE_ADMIN} already existing.
 * </p>
 */
@RequiredArgsConstructor
@Configuration
@Order(1)
public class RoleInitializer implements CommandLineRunner {


    private final RoleRepository roleRepository;


    @Override
    public void run(String... args) throws Exception {
        createRoleIfMissing(ROLE_USER);
        createRoleIfMissing(ROLE_ADMIN);
    }


    private void createRoleIfMissing(RoleType roleName) {
        roleRepository.findByName(roleName).orElseGet(() -> {
            Role role = new Role();
            role.setName(roleName);
            return roleRepository.save(role);
        });
    }
}


