package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderItemDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderItemRequestDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.OrderItemMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderItem;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.OrderItemRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.OrderItemService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.OrderService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Owns ORDER_ITEM only: its single repo is OrderItemRepo. The parent order is
// always resolved through OrderService (getOrderEntityById + updateTotals) and
// the product through ProductService, so no other module's repo is touched here.
@Service
@RequiredArgsConstructor
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepo orderItemRepo;
    private final OrderItemMapper orderItemMapper;
    private final MessageResolver messageResolver;

    @Cacheable(value = "orderItems", key = "'byOrder-' + #orderId + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public List<OrderItemDTO> getOrderItemsByOrderId(Long orderId) {
       return orderItemMapper.convertFromOrderItemListToOrderItemDtoList(
               orderItemRepo.findByOrderIdOrderByIdAsc(orderId)
       );
    }

    @Cacheable(value = "orderItems", key = "'dto-' + #id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public OrderItemDTO getOrderItemById(Long id) {
        return orderItemMapper.convertFromOrderItemToOrderItemDto(
                findOrderItemOrThrow(id)
        );
    }

    private OrderItem findOrderItemOrThrow(Long id){
        return orderItemRepo.findById(id).orElseThrow(
                () -> new NotFoundException(
                        messageResolver.resolve("orderItem.not.found", id)
                )
        );
    }
}
