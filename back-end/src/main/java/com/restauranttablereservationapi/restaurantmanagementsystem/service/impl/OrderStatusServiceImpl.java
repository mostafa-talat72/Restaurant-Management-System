package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.OrderStatusDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.RoleDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.dto.UserDTO;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.OrderStatusMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.OrderStatusRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.OrderStatusService;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OrderStatusServiceImpl implements OrderStatusService {

    private final OrderStatusRepo orderStatusRepo;
    private final OrderStatusMapper orderStatusMapper;
    private final UserService userService;
    private final MessageResolver messageResolver;

    @Cacheable(value = "orderStatuses", key = "'all-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public List<OrderStatusDTO> getAllOrderStatuses() {
       return orderStatusMapper.convertFromOrderStatusListToOrderStatusDtoList(
               orderStatusRepo.findAllByOrderByIdAsc()
       );
    }

    @Cacheable(value = "orderStatuses", key = "'codesOfUser-' + T(org.springframework.security.core.context.SecurityContextHolder).getContext().getAuthentication().getName() + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true, unless = "#result == null")
    @Transactional(readOnly = true)
    @Override
    public List<String> getOrderStatusCodeOfUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserDTO userDTO = userService.getUserByUsername(username);
        return  userDTO.getRoles().stream()
                .filter(Objects::nonNull)
                .map(RoleDTO::getOrderStatuses)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .map(OrderStatusDTO::getCode)
                .distinct()
                .toList();

    }

    // Not cached: returns DTO lists whose nested types do not round-trip
    // through the JSON cache serializer reliably; callers needing speed
    // should cache getOrderStatusCodeOfUser() (plain strings) instead.
    @Transactional(readOnly = true)
    @Override
    public List<OrderStatusDTO> getOrderStatusOfUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserDTO userDTO = userService.getUserByUsername(username);
        return  userDTO.getRoles().stream()
                .filter(Objects::nonNull)
                .map(RoleDTO::getOrderStatuses)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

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
