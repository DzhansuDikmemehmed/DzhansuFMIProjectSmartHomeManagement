package org.fmi.SmartHomeDeviceManagementSystem.mapper;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Role;
import org.fmi.SmartHomeDeviceManagementSystem.entities.User;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.RegisterRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.authentication.UserResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.UserMapper;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.UserMapperImpl;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType.ROLE_USER;
import static org.assertj.core.api.Assertions.assertThat;

public class UserMapperTest {

    private final UserMapper userMapper = new UserMapperImpl();

    @Test
    void testToUser_shouldMapToUser_whenMapping() {
        //Given
        RegisterRequestDTO registerRequestDTO = new RegisterRequestDTO(
                "Dzhansu",
                "Dikmemehmed",
                "dzh@example.com",
                "0812314562",
                "Dzh_!",
                "Dzh_1"
        );

        //When
        User user = userMapper.toUser(registerRequestDTO);

        //Then
        assertThat(user.getFirstName()).isEqualTo("Dzhansu");
        assertThat(user.getLastName()).isEqualTo("Dikmemehmed");
        assertThat(user.getEmail()).isEqualTo("dzh@example.com");
        assertThat(user.getPhoneNumber()).isEqualTo("0812314562");
        assertThat(user.getRoles()).isEmpty();
        assertThat(user.getPassword()).isNull();
    }

    @Test
    void testToResponse_shouldMapToUserResponseDTO_whenMapping() {
        //Given
        Role role = new Role();
        role.setName(ROLE_USER);
        User user = new User();
        user.setFirstName("Dzhansu");
        user.setLastName("Dikmemehmed");
        user.setPassword("Dzh_!");
        user.setEmail("dzh@example.com");
        user.setPhoneNumber("0891727389");
        user.setRoles(Set.of(role));

        //When
        UserResponseDTO responseDTO = userMapper.toResponseDTO(user);

        //Then
        assertThat(responseDTO.email()).isEqualTo("dzh@example.com");
        assertThat(responseDTO.firstName()).isEqualTo("Dzhansu");
        assertThat(responseDTO.lastName()).isEqualTo("Dikmemehmed");
        assertThat(responseDTO.phoneNumber()).isEqualTo("0891727389");
        assertThat(responseDTO.roles()).contains("ROLE_USER");
    }

    @Test
    void testToResponse_shouldReturnEmptyRoles_whenUserHasNoRoles() {
        //Given
        User user = new User();
        user.setRoles(Set.of());

        //When
        UserResponseDTO responseDTO = userMapper.toResponseDTO(user);

        //Then
        assertThat(responseDTO.roles()).isEmpty();
    }
}
