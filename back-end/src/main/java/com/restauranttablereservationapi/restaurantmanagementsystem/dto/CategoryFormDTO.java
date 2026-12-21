package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Form (edit) view of a category: the name keeps the full language Map so the
// edit form can populate one row per stored language.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryFormDTO {

    private Long id;

    private Map<String, String> name;

    private String logo;

    private String flag;
}
