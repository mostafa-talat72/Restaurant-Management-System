package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Form (edit) view of a user: the profile keeps its form view (its name and
// address are form fields in both languages), while roles link through the
// regular RoleDTO.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserFormDTO {

    private Long id;

    private String username;

    private String password;

    private UserDetailsFormDTO userDetails;

    private List<RoleDTO> roles;
}
