package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.dto.*;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.NotFoundException;
import com.restauranttablereservationapi.restaurantmanagementsystem.exception.UnauthorizedException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.*;
import com.restauranttablereservationapi.restaurantmanagementsystem.mapper.OrderMapper;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.*;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.OrderRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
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
import java.util.Map;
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

    @CacheEvict(value = "orders", allEntries = true)
    @Cacheable(value = "orders", key = "#result.id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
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

    @Cacheable(value = "orders", key = "'orderStatusCode-' + #orderStatusCode + '-page-' + #page + '-size-' + #size + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public PageDto<OrderDTO> getPendingOrders(String orderStatusCode,Integer page, Integer size) {
        Pageable pageable = repoHelper.checkPageValidation(page, size);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserDTO userDTO = userService.getUserByUsername(username);
        List<String> roles = userDTO.getRoles().stream()
                .map(RoleDTO::getCode).toList();

        List<String> orderStatusCodes =
                orderStatusCode.isEmpty()?
                        orderStatusService.getOrderStatusCodeOfUser():List.of(orderStatusCode);

        Page<Order> orders = orderRepo.findOrdersByCodes(orderStatusCodes, pageable);

        return PageDto.from(orders.map(
                orderMapper::convertFromOrderToOrderDto
        ));
    }

    @Cacheable(value = "orders", key = "'my-' + '-page-' + #page + '-size-' + #size + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()" )
    @Transactional(readOnly = true)
    @Override
    public PageDto<OrderDTO> getMyOrders(Integer page, Integer size) {
        Pageable pageable = repoHelper.checkPageValidation(page, size);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserDTO userDTO = userService.getUserByUsername(username);
        Page<Order> orders = orderRepo.findByUserIdOrderByIdDesc(userDTO.getId(),pageable);
        return PageDto.from(orders.map(
                orderMapper::convertFromOrderToOrderDto
        ));
    }

    @CacheEvict(value = "orders", allEntries = true)
    @CachePut(value = "orders", key = "#orderId + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()")
    @Transactional
    @Override
    public OrderDTO completeTask(Long orderId, TaskDecision taskDecision) {

        Order order = findOrderOrThrow(orderId);
        if (Objects.isNull(order.getProcessInstanceKey())) {
            throw new BadRequestException(
                    messageResolver.resolve("order.process.not.started", orderId)
            );
        }

        String currentStatus = order.getOrderStatus().getCode();
        List<String> orderStatusCodes = orderStatusService.getOrderStatusCodeOfUser();
        if (!orderStatusCodes.contains(currentStatus)) {
            throw new BadRequestException(
                    messageResolver.resolve("order.task.not.allowed", orderId, currentStatus)
            );
        }

        // Switch on the enum, not on code.name(): case labels must be compile-time
        // constants and an enum constant is; Enum.name() is not.
        switch (OrderStatusCode.valueOf(currentStatus)) {
            case PENDING_KITCHEN_REVIEW:
                completeKitchenReview(order, requireDecision(taskDecision));
                break;
            case PENDING_PAYMENT:
                completePayment(order, requireDecision(taskDecision));
                break;
            case PREPARING:
                completeOrderExecution(order);
                break;
            case OUT_FOR_DELIVERY:
                completeDelivery(order);
                break;
            default:
                throw new BadRequestException(
                        messageResolver.resolve("order.task.not.available", orderId, currentStatus)
                );
        }

        return orderMapper.convertFromOrderToOrderDto(findOrderOrThrow(orderId));
    }

    private void completeKitchenReview(Order order, boolean approved) {
        String decision = approved
                ? OrderDecisionValue.APPROVE.name()
                : OrderDecisionValue.REJECT.name();

        workFlowService.completeTask(
                order.getProcessInstanceKey(),
                OrderProcessElementId.kitchenReviewTaskId.name(),
                Map.of(OrderProcessVariable.kitchenReviewStatus.name(), decision)
        );

        updateOrderStatus(
                order.getId(),
                approved
                        ? OrderStatusCode.PENDING_PAYMENT.name()
                        : OrderStatusCode.REJECTED_KITCHEN.name()
        );
    }

    private void completePayment(Order order, boolean approved) {
        String decision = approved
                ? OrderDecisionValue.APPROVE.name()
                : OrderDecisionValue.REJECT.name();

        workFlowService.completeTask(
                order.getProcessInstanceKey(),
                OrderProcessElementId.paymentOrderId.name(),
                Map.of(OrderProcessVariable.paymentStatus.name(), decision)
        );

        updateOrderStatus(
                order.getId(),
                approved
                        ? OrderStatusCode.PREPARING.name()
                        : OrderStatusCode.REJECTED_PAYMENT.name()
        );
    }

    private void completeOrderExecution(Order order) {
        workFlowService.completeTask(
                order.getProcessInstanceKey(),
                OrderProcessElementId.orderExecutionTaskId.name(),
                Map.of()
        );

        updateOrderStatus(order.getId(), OrderStatusCode.OUT_FOR_DELIVERY.name());
    }

    private void completeDelivery(Order order) {
        workFlowService.completeTask(
                order.getProcessInstanceKey(),
                OrderProcessElementId.readyAndDeliveryTaskId.name(),
                Map.of()
        );

        updateOrderStatus(order.getId(), OrderStatusCode.COMPLETED.name());
    }

    private boolean requireDecision(TaskDecision taskDecision) {
        if (taskDecision == null || taskDecision.getDecision() == null) {
            throw new BadRequestException(messageResolver.resolve("order.decision.required"));
        }
        return taskDecision.getDecision();
    }

    @Cacheable(value = "orders", key = "#id + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public OrderDTO getOrderById(Long id) {
        OrderDTO orderDTO = orderMapper.convertFromOrderToOrderDto(
                findOrderOrThrow(id)
        );
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        UserDTO userDTO = userService.getUserByUsername(username);
       boolean canAccess= userDTO.getRoles().stream()
               .filter(Objects::nonNull)
               .map(RoleDTO::getOrderStatuses)
               .filter(Objects::nonNull)
               .flatMap(List::stream)
               .filter(Objects::nonNull)
               .anyMatch(orderStatusDTO -> orderStatusDTO.getCode().equals(orderDTO.getOrderStatus().getCode()));
       if(!canAccess) {
           throw new AccessDeniedException(
                   messageResolver.resolve("error.forbidden")
           );
       }
        return orderDTO;
    }

    @Cacheable(value = "orders", key = "'processInstanceKey-' + #processInstanceKey + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()", sync = true)
    @Transactional(readOnly = true)
    @Override
    public OrderDTO getOrderByProcessInstanceKey(Long processInstanceKey) {
        // TODO: orderRepo.findByProcessInstanceKey(key) orElseThrow
        // NotFoundException("order.not.found.byProcess", key).
        throw new UnsupportedOperationException("TODO: implement getOrderByProcessInstanceKey");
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

    @CacheEvict(value = "orders", allEntries = true)
    @CachePut(value = "orders", key = "#orderId + '-' + T(org.springframework.context.i18n.LocaleContextHolder).getLocale().getLanguage()")
    @Transactional
    @Override
    public OrderDTO updateOrderStatus(Long orderId, String statusCode) {
        OrderStatus orderStatus = orderStatusService.getOrderStatusEntityByCode(statusCode);
        Order order = findOrderOrThrow(orderId);

        order.setOrderStatus(orderStatus);

        return orderMapper.convertFromOrderToOrderDto(orderRepo.save(order));
    }

    private Order findOrderOrThrow(Long id){
        return orderRepo.findById(id).orElseThrow(
                () -> new NotFoundException(messageResolver.resolve("order.not.found", id))
        );
    }
}
