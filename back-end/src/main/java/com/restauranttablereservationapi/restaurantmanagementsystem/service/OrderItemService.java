package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderItemDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderItemRequestDTO;

import java.util.List;

// Line-level contract for an order. Lines are still owned by the order (cascade),
// so every write recomputes the order totals through OrderService; that keeps a
// single source of truth for totalQuantity/totalPrice.
public interface OrderItemService {

    List<OrderItemDTO> getOrderItemsByOrderId(Long orderId);

    OrderItemDTO getOrderItemById(Long id);
}
