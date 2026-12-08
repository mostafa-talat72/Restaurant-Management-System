package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Payload for POST /chefs. The id is database generated, never sent by the client.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChefRequestDTO {

    @NotBlank(message = "{chef.name.required}")
    @Size(max = 100, message = "{chef.name.size}")
    private String name;

    @Size(max = 255, message = "{chef.logoPath.size}")
    private String logoPath;

    @Size(max = 255, message = "{chef.link.size}")
    private String facebookLink;

    @Size(max = 255, message = "{chef.link.size}")
    private String instagramLink;

    @Size(max = 255, message = "{chef.link.size}")
    private String twitterLink;

    @NotBlank(message = "{chef.specialty.required}")
    @Size(max = 255, message = "{chef.specialty.size}")
    private String specialty;
}
