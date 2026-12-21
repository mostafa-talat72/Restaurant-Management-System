package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

// Form (edit) view of a product: localized fields keep the full Map so the
// edit form can populate one row per stored language. Display endpoints use
// ProductDTO (single String in the request language) instead.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductFormDTO {

    private Long id;

    private Map<String, String> name;

    private String image;

    private Map<String, String> description;

    private BigDecimal price;

    private CategoryDTO category;

    private ProductStatusDTO status;
}
