package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Read model for a chef. The entity has no relations, so every column is exposed.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChefDTO {

    private Long id;

    private String name;

    private String logoPath;

    private String facebookLink;

    private String instagramLink;

    private String twitterLink;

    private String specialty;
}
