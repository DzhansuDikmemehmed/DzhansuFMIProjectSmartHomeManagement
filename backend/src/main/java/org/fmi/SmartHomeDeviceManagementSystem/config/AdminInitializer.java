package org.fmi.SmartHomeDeviceManagementSystem.config;




import org.fmi.SmartHomeDeviceManagementSystem.entities.Role;
import org.fmi.SmartHomeDeviceManagementSystem.entities.User;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.RoleRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.UserRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.UserRoleNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType.ROLE_ADMIN;

/**
 * Runs after {@link RoleInitializer}, which must seed {@code ROLE_ADMIN} first.
 */
@Configuration
@RequiredArgsConstructor
@Order(2)
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        if (adminAlreadyExists()) return;
        createAdmin();
    }

    private void createAdmin() {
        Role adminRole = getRole(ROLE_ADMIN);
        User admin = new User();
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setEmail("admin@admin.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRoles(Set.of(adminRole));
        userRepository.save(admin);
    }

    private Role getRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseThrow(() -> new UserRoleNotFoundException(roleType + " not found"));
    }

    private boolean adminAlreadyExists() {
        return userRepository.existsByRoles_name(ROLE_ADMIN);
    }
}
