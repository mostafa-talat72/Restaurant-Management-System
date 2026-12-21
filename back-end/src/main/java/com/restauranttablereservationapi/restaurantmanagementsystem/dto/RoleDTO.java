package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Read model for a role. The "users" side stays on the entity (that is the
// many-to-many inverse and would recurse back into UserDTO). The statuses are
// included because a role owns the list of order statuses it can access.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleDTO {

    private Long id;

    private String code;

    private String name;

    private List<OrderStatusDTO> orderStatuses;
}
