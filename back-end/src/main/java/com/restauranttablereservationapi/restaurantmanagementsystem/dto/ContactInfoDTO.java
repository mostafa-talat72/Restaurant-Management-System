package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Read model for a contact entry. The sender's name lives on the user profile
// (UserDetails), not on this row, so every column left is exposed.
// The entity has no relations.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactInfoDTO {

    private Long id;

    private String email;

    private String subject;

    private String message;
}
