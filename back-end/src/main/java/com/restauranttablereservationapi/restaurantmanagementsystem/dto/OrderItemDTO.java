package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// One order line as returned to clients; the nested product is mapped by
// ProductMapper, so OrderItemMapper must list it in "uses".
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {

    private Long id;

    private ProductDTO product;

    private Integer quantity;
}
