package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.PageDto;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.TaskDecision;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Order;

import java.math.BigDecimal;

// DTO-only contract. List methods return rows ordered by ID DESC (newest
// first). Status changes are mirrored into ORDERS.order_status_id by this
// service because the engine only runs the BPMN and never writes to the app DB.
public interface OrderService {

    // Saves the order with its lines, computes the totals, then starts
    // orderRequestProcessId and stores the returned processInstanceKey.
    OrderDTO createOrder(OrderRequestDTO requestDTO);

    PageDto<OrderDTO> getPendingOrders(String orderStatusCode,Integer page, Integer size);

    PageDto<OrderDTO> getMyOrders(Integer page, Integer size);

    OrderDTO completeTask(Long orderId, TaskDecision taskDecision);

    OrderDTO getOrderById(Long id);

    // Used when a Camunda task carries the instance key but not the order id.
    OrderDTO getOrderByProcessInstanceKey(Long processInstanceKey);


    // Owns totalQuantity/totalPrice, so line changes report the recomputed values
    // here instead of writing these columns from another module.
    void updateTotals(Long orderId, Integer totalQuantity, BigDecimal totalPrice);

    // Sets CANCELLED and cancels the linked Camunda instance when it is still running.
    void cancelOrder(Long id);

    void deleteOrder(Long id);

    // Called by OrderValidationWorker and by the user-task endpoints so the row
    // stays in sync with the BPMN state after each step.
    OrderDTO updateOrderStatus(Long orderId, String statusCode);
}
