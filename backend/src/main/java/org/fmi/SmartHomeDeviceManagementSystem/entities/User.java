package org.fmi.SmartHomeDeviceManagementSystem.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a user in the Smart Home Device Management System.
 * <p>
 * This entity stores the personal information, authentication credentials,
 * and roles associated with a user. It is mapped to the {@code users} table
 * in the database.
 * </p>
 */
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Size(min = 2, max = 50)
    @NotBlank(message = "First name is required")
    private String firstName;

    @Size(min = 2, max = 50)
    @NotBlank(message = "Last name is required")
    private String lastName;

    @Email(message = "Invalid email")
    @NotBlank(message = "Email cannot be empty")
    @Size(max = 255)
    private String email;

    private String phoneNumber;

    @Size(min = 6, max = 255)
    @JsonIgnore
    private String password;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    private String avatarUrl;
}
