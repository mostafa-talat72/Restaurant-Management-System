package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.*;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderStatusCode;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RepoHelper;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.OrderMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.*;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.OrderRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final String PROCESS_ID = "orderRequestProcessId";

    private final OrderRepo orderRepo;
    private final OrderMapper orderMapper;
    private final OrderStatusService orderStatusService;
    private final UserService userService;
    private final ProductService productService;
    private final MessageResolver messageResolver;
    private final WorkFlowService workFlowService;
    private final RepoHelper repoHelper;

    @Transactional
    @Override
    public OrderDTO createOrder(OrderRequestDTO requestDTO) {
        String userName = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userService.getUserEntityByUsername(userName);

        Order order = orderMapper.convertFromOrderRequestDtoToOrder(requestDTO);

        List<OrderItem> orderItems = requestDTO.getItems().stream()
                .map(orderItemRequestDTO ->{
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProduct(productService.getProductEntityById(orderItemRequestDTO.getProductId()));
                    orderItem.setQuantity(orderItemRequestDTO.getQuantity());
                    return orderItem;
                }
                ).toList();

        int totalQuantity = orderItems.stream().mapToInt(OrderItem::getQuantity).sum();
        BigDecimal totalPrice = orderItems.stream()
                .map(orderItem -> {
                    return orderItem.getProduct().getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        OrderStatus orderStatus = orderStatusService.getOrderStatusEntityByCode(
                OrderStatusCode.CREATED.name());

        order.setUser(user);
        order.setOrderStatus(orderStatus);
        order.setTotalQuantity(totalQuantity);
        order.setTotalPrice(totalPrice);
        order.setOrderRef("ORD-" + user.getId() +"-" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("MMddyyHHmmss")));

        order.setOrderItems(orderItems);
        for(OrderItem orderItem: orderItems)
            orderItem.setOrder(order);

        order = orderRepo.save(order);
        Long processInstanceKey = workFlowService.startProcess(order.getId(), user.getId(), order.getOrderRef());
        order.setProcessInstanceKey(processInstanceKey);
        return orderMapper.convertFromOrderToOrderDto(
                orderRepo.save(order)
        );
    }

    @Transactional(readOnly = true)
    @Override
    public Page<OrderDTO> getPendingOrders(Integer page, Integer size) {
        Pageable pageable = repoHelper.checkPageValidation(page, size);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserDTO userDTO = userService.getUserByUsername(username);
        List<String> roles = userDTO.getRoles().stream()
                .map(RoleDTO::getCode).toList();
        System.out.println("----------------------->" + roles);

        List<String> orderStatusCodes = userDTO.getRoles().stream()
                .filter(Objects::nonNull)
                .map(RoleDTO::getOrderStatuses)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .map(OrderStatusDTO::getCode)
                .distinct()
                .toList();

        System.out.println("----------------------->" + orderStatusCodes);

        Page<Order> orders = orderRepo.findOrdersByCodes(orderStatusCodes, pageable);

        return orders.map(
                orderMapper::convertFromOrderToOrderDto
        );
    }

    @Transactional(readOnly = true)
    @Override
    public Page<OrderDTO> getMyOrders(Integer page, Integer size) {
        Pageable pageable = repoHelper.checkPageValidation(page, size);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserDTO userDTO = userService.getUserByUsername(username);
        Page<Order> orders = orderRepo.findByUserIdOrderByIdDesc(userDTO.getId(),pageable);
        return orders.map(
                orderMapper::convertFromOrderToOrderDto
        );
    }

    @Transactional(readOnly = true)
    @Override
    public Page<OrderDTO> getOrdersByStatus(String code, Integer page, Integer size) {
        // TODO: validate the code through
        // orderStatusService.getOrderStatusEntityByCode(code) (404 on unknown),
        // then orderRepo.findByOrderStatus_CodeOrderByIdDesc(code, pageable).
        throw new UnsupportedOperationException("TODO: implement getOrdersByStatus");
    }

    @Transactional(readOnly = true)
    @Override
    public OrderDTO getOrderById(Long id) {
        // TODO: orderRepo.findWithItemsById(id) orElseThrow
        // NotFoundException("order.not.found", id), mapped to OrderDTO.
        throw new UnsupportedOperationException("TODO: implement getOrderById");
    }

    @Transactional(readOnly = true)
    @Override
    public OrderDTO getOrderByProcessInstanceKey(Long processInstanceKey) {
        // TODO: orderRepo.findByProcessInstanceKey(key) orElseThrow
        // NotFoundException("order.not.found.byProcess", key).
        throw new UnsupportedOperationException("TODO: implement getOrderByProcessInstanceKey");
    }

    @Transactional(readOnly = true)
    @Override
    public Order getOrderEntityById(Long id) {
        // TODO: orderRepo.findById(id) orElseThrow
        // NotFoundException("order.not.found", id); reuse it as the private
        // findOrderOrThrow used by the other methods.
        throw new UnsupportedOperationException("TODO: implement getOrderEntityById");
    }

    @Transactional
    @Override
    public void updateTotals(Long orderId, Integer totalQuantity, BigDecimal totalPrice) {
        // TODO: load the order, set both values as received (the caller computed
        // them from the lines it owns), save; updatedAt is refreshed by @PreUpdate.
        throw new UnsupportedOperationException("TODO: implement updateTotals");
    }

    @Transactional
    @Override
    public void cancelOrder(Long id) {
        // TODO: load the order, reject final statuses (COMPLETED, the three
        // REJECTED_* values and CANCELLED) with BadRequestException
        // ("order.cannot.cancel", id, code), set
        // orderStatusService.getOrderStatusEntityByCode(
        //     OrderStatusCode.CANCELLED.name()),
        // and when processInstanceKey is not null call
        // workflowService.cancelProcess(key).
        throw new UnsupportedOperationException("TODO: implement cancelOrder");
    }

    @Transactional
    @Override
    public void deleteOrder(Long id) {
        // TODO: orderRepo.delete(findOrderOrThrow(id)); the lines go with it
        // because of cascade = ALL + orphanRemoval on Order.orderItems. Cancel a
        // still-running instance first (skip final statuses).
        throw new UnsupportedOperationException("TODO: implement deleteOrder");
    }

    @Transactional
    @Override
    public void updateOrderStatus(Long orderId, String statusCode) {
        OrderStatus orderStatus = orderStatusService.getOrderStatusEntityByCode(statusCode);
        Order order = findOrderOrThrow(orderId);

        order.setOrderStatus(orderStatus);

        orderRepo.save(order);
    }

    private Order findOrderOrThrow(Long id){
        return orderRepo.findById(id).orElseThrow(
                () -> new NotFoundException(messageResolver.resolve("order.not.found", id))
        );
    }

}
