package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Read model for a category. The "products" collection stays on the entity:
// exposing it here would serialize the whole lazy list (and recurse back into
// ProductDTO). Use GET /categories/{id}/products once that endpoint exists.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDTO {

    private Long id;

    private String name;

    private String logo;

    private String flag;
}
