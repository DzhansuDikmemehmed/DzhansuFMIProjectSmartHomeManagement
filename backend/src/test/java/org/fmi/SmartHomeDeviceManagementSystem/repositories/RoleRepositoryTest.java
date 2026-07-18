package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType.ROLE_USER;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class RoleRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void testFindByName_shouldReturnRole_whenRoleExists() {
        //Given
        Role role = new Role();
        role.setName(ROLE_USER);
        roleRepository.save(role);

        //When
        Optional<Role> user = roleRepository.findByName(ROLE_USER);

        //Then
        assertThat(user).isPresent();
        assertThat(user.get().getName()).isEqualTo(ROLE_USER);
    }

    @Test
    void testFindByName_shouldReturnEmpty_whenRoleDoesNotExist() {
        //When
        Optional<Role> nonExistingRole = roleRepository.findByName(null);

        //Then
        assertThat(nonExistingRole).isNotPresent();
    }
}
