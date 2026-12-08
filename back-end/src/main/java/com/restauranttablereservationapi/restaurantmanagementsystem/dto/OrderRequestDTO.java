package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Payload for creating an order. The user and the products arrive as flat ids
// and the service resolves them, same as categoryId in ProductRequestDTO.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDTO {

     // @Valid is required so the constraints inside each line are actually checked.
    @NotEmpty(message = "{order.items.required}")
    @Valid
    private List<OrderItemRequestDTO> items;
}
