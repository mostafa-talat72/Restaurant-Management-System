package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderStatusMapper {

    OrderStatusDTO convertFromOrderStatusToOrderStatusDto(OrderStatus orderStatus);

    List<OrderStatusDTO> convertFromOrderStatusListToOrderStatusDtoList(List<OrderStatus> orderStatuses);
}
