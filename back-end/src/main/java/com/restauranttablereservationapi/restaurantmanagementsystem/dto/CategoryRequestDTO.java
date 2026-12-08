package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Payload for POST/PUT /categories. The id, and the products list that lives on
// the entity, are never accepted from the client.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequestDTO {

    @NotBlank(message = "{category.name.required}")
    @Size(max = 100, message = "{category.name.size}")
    private String name;

    @Size(max = 255, message = "{category.logo.size}")
    private String logo;

    @Size(max = 255, message = "{category.flag.size}")
    private String flag;
}
