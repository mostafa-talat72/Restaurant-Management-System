package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;

import java.util.List;

// Read-only lookup contract used by the UI for status filters and labels, and
// by the order module for attaching the status row (same shape as
// UserService.getUserEntityById).
public interface OrderStatusService {

    List<OrderStatusDTO> getAllOrderStatuses();

    OrderStatusDTO getOrderStatusByCode(String code);

    OrderStatus getOrderStatusEntityByCode(String code);
}
