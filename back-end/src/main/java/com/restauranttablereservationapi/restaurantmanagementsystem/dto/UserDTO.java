package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Read model for a user. No password, and profile/roles stay nested DTOs so the
// lazy relations serialize as data instead of bidirectional references.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;

    private String username;

    private String password;

    private UserDetailsDTO userDetails;

    private List<RoleDTO> roles;
}
