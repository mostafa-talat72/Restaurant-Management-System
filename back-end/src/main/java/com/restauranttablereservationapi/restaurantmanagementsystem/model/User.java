package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Application account. Roles are a many-to-many through USERS_ROLES, and the
// profile row is shared with UserDetails (the FK lives on this side).
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "USERS")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{user.username.required}")
    @Size(max = 100, message = "{user.username.size}")
    @Pattern(regexp = "^[A-Za-z0-9._-]{3,100}$", message = "{user.username.pattern}")
    @Column(nullable = false, unique = true)
    private String username;

    // Stored already hashed by the service; a unique constraint would wrongly stop
    // two accounts from sharing the same password. No @Pattern here: it would run
    // against the BCrypt hash, not the raw password (that check belongs on the DTO).
    @NotBlank(message = "{user.password.required}")
    @Size(max = 255, message = "{user.password.size}")
    @Column(nullable = false)
    private String password;

    @OneToOne(mappedBy = "user")
    private UserDetails userDetails;

    @ManyToMany
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {"user_id", "role_id"}
            )
    )
    private List<Role> roles;
}
