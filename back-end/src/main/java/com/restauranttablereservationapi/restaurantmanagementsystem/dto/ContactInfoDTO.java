package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Read model for a contact entry. The entity has no relations, so every column is exposed.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactInfoDTO {

    private Long id;

    private String name;

    private String email;

    private String subject;

    private String message;
}
