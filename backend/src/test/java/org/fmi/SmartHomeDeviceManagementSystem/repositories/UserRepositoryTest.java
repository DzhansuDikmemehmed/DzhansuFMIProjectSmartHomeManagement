package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import org.fmi.SmartHomeDeviceManagementSystem.entities.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void testFindByEmail_shouldReturnUser_whenEmailExists() {
        //Given
        User user = createUser();
        userRepository.save(user);

        //When
        Optional<User> byEmail = userRepository.findByEmail("dzh@example.com");

        //Then
        assertThat(byEmail.get()).isEqualTo(user);
    }

    @Test
    void testFindByEmail_shouldReturnNoUser_whenNoSuchUserWithEmailExists() {
        //When
        Optional<User> byEmail = userRepository.findByEmail("d@ex.com");

        //Then
        assertThat(byEmail).isNotPresent();
    }

    @Test
    void testDeleteUser_shouldDelete_whenDeleting() {
        //Given
        User user = createUser();
        userRepository.save(user);

        //When
        userRepository.delete(user);

        //Then
        assertThat(userRepository.findById(user.getId())).isNotPresent();
    }

    @Test
    void testSaveUser_shouldSave_whenSaving() {
        //Given
        User user = createUser();

        //When
        userRepository.save(user);

        //Then
        assertThat(userRepository.findById(user.getId())).isPresent();
    }

    private User createUser() {
        User user = new User();
        user.setFirstName("Dzhansu");
        user.setLastName("Dikmemehmed");
        user.setPhoneNumber("0892786543");
        user.setEmail("dzh@example.com");
        user.setPassword("Dzhansu_1!");
        return user;
    }
}
