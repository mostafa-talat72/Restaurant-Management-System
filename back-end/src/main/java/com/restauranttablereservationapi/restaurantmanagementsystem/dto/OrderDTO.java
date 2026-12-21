package com.restauranttablereservationapi.restaurantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

// Full order view. The customer is flattened to id + username so the response
// does not expose the whole user row to every role reading the order.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

    private Long id;

    private String user;

    private String orderRef;

    private OrderStatusDTO orderStatus;

    private Integer totalQuantity;

    private BigDecimal totalPrice;

    private Long processInstanceKey;

    private Date createdAt;

    private String createdBy;

    private Date updatedAt;

    private String updatedBy;

    private List<OrderItemDTO> items;
}
