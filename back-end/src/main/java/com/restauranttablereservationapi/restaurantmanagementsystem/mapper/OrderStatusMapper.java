package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderStatusFormDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = LocalizedTextMapper.class)
public interface OrderStatusMapper {

    @Mapping(target = "name", qualifiedByName = "localized")
    OrderStatusDTO convertFromOrderStatusToOrderStatusDto(OrderStatus orderStatus);

    List<OrderStatusDTO> convertFromOrderStatusListToOrderStatusDtoList(List<OrderStatus> orderStatuses);

    OrderStatusFormDTO convertFromOrderStatusToOrderStatusFormDto(OrderStatus orderStatus);

    List<OrderStatusFormDTO> convertFromOrderStatusListToOrderStatusFormDtoList(List<OrderStatus> orderStatuses);
}
