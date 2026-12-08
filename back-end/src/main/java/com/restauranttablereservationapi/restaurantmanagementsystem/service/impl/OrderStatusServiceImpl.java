package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.OrderStatusMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.OrderStatusRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.OrderStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderStatusServiceImpl implements OrderStatusService {

    private final OrderStatusRepo orderStatusRepo;
    private final OrderStatusMapper orderStatusMapper;
    private final MessageResolver messageResolver;

    @Transactional(readOnly = true)
    @Override
    public List<OrderStatusDTO> getAllOrderStatuses() {
       return orderStatusMapper.convertFromOrderStatusListToOrderStatusDtoList(
               orderStatusRepo.findAllByOrderByIdAsc()
       );
    }

    @Transactional(readOnly = true)
    @Override
    public OrderStatusDTO getOrderStatusByCode(String code) {
        return orderStatusMapper.convertFromOrderStatusToOrderStatusDto(
                findOrderStatusByCodeOrThrow(code)
        );
    }

    @Transactional(readOnly = true)
    @Override
    public OrderStatus getOrderStatusEntityByCode(String code) {
        return findOrderStatusByCodeOrThrow(code);
    }

    private OrderStatus findOrderStatusByCodeOrThrow(String code){
        return  orderStatusRepo.findByCode(code).orElseThrow(
                () -> new NotFoundException(messageResolver.resolve("order.status.not.found", code))
        );
    }
}
