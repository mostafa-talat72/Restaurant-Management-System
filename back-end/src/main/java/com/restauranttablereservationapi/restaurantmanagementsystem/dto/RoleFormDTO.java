package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

// Form (edit) view of a role: localized fields keep the full language Map.
// Nested statuses link through the regular OrderStatusDTO (single-language).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleFormDTO {

    private Long id;

    private String code;

    private Map<String, String> name;

    private List<OrderStatusDTO> orderStatuses;
}
