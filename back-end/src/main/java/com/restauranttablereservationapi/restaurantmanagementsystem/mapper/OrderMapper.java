package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// The status row and the order lines have their own mappers.
@Mapper(componentModel = "spring", uses = {OrderStatusMapper.class, OrderItemMapper.class})
public interface OrderMapper {


    // OrderDTO.user is a String (the customer username) while Order.user is a User
    // entity; the nested source path flattens it (and MapStruct null-checks user).
    @Mapping(target = "user", source = "user.username")
    @Mapping(target = "items", source = "orderItems")
    OrderDTO convertFromOrderToOrderDto(Order order);

    List<OrderDTO> convertFromOrderListToOrderDtoList(List<Order> orders);

    // Every business field is set by the service: user resolved from userId,
    // status starts as CREATED, totals computed from the lines, and orderRef /
    // processInstanceKey generated when the Camunda instance starts.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "orderStatus", ignore = true)
    @Mapping(target = "totalQuantity", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "orderRef", ignore = true)
    @Mapping(target = "processInstanceKey", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    // Audit fields are filled by Spring Data auditing, never from the request.
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Order convertFromOrderRequestDtoToOrder(OrderRequestDTO requestDTO);
}
