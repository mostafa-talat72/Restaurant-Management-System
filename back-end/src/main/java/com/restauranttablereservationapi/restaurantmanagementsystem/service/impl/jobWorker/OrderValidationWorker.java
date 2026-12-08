package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl.jobWorker;

import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderDecisionValue;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderProcessVariable;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderStatusCode;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.OrderService;
import io.camunda.client.annotation.JobWorker;
import io.camunda.client.annotation.Variable;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class OrderValidationWorker {

    private static final Logger log =
            LoggerFactory.getLogger(OrderValidationWorker.class);
    private final OrderService orderService;
    @JobWorker(type = "OrderValidationWorker")
    public Map<String, Object> validateOrder(@Variable Long orderId) {

        log.info("========== ORDER VALIDATION WORKER STARTED ==========");
        OrderDecisionValue decision = OrderDecisionValue.APPROVE;

        // The DB status mirrors the workflow position: an approved order waits
        // at kitchenReviewTaskId, a rejected one ends at autoRejectEventId.
        OrderStatusCode nextStatus=  OrderStatusCode.PENDING_KITCHEN_REVIEW;
        orderService.updateOrderStatus(orderId, nextStatus.name());

        log.info("Automatic validation result: {} -> order status {}",
                decision.name(), nextStatus.name());

        return Map.of(OrderProcessVariable.autoOrderStatus.name(), decision.name());
    }
}