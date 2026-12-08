package com.restauranttablereservationapi.restaurantmanagementsystem.mapper;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderItemDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderItemRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

// The nested product row is produced by ProductMapper.
@Mapper(componentModel = "spring", uses = ProductMapper.class)
public interface OrderItemMapper {

    OrderItemDTO convertFromOrderItemToOrderItemDto(OrderItem orderItem);

    List<OrderItemDTO> convertFromOrderItemListToOrderItemDtoList(List<OrderItem> orderItems);

    // "product" is resolved by the service from requestDTO.productId and "order"
    // is set by the service once the Order shell exists; id is DB generated.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "order", ignore = true)
    OrderItem convertFromOrderItemRequestDtoToOrderItem(OrderItemRequestDTO requestDTO);
}
