package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

// Form (edit) view of an order status: the name keeps the full language Map.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusFormDTO {

    private Long id;

    private String code;

    private Map<String, String> name;
}
