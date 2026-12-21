package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// Full product view: the nested category row is mapped by CategoryMapper, so
// ProductMapper must list it in "uses".
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    private Long id;

    private String name;

    private String image;

    private String description;

    private BigDecimal price;

    private CategoryDTO category;

    private ProductStatusDTO status;
}
