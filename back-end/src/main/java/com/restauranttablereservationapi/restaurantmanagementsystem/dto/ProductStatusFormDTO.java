package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Form (edit) view of a product status: the name keeps the full language Map.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatusFormDTO {

    private Long id;

    private String code;

    private Map<String, String> name;
}
