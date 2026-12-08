package com.restauranttablereservationapi.restaurantmanagementsystem.config;

import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderStatusCode;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.OrderStatusRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

// Same pattern as RoleSeeder: ORDER_STATUS has no create endpoint, so the
// lifecycle rows are seeded on startup. Existing codes are left untouched, so
// restarts are idempotent and manual name edits in the DB survive.
@Component
@Order(2)
@RequiredArgsConstructor
public class OrderStatusSeeder implements CommandLineRunner {

    private final OrderStatusRepo orderStatusRepo;

    // LinkedHashMap keeps the seed order (happy path first, then the rejections);
    // the key is the code and the value is the label stored in the row.
    private static final Map<OrderStatusCode, String> STATUSES = new LinkedHashMap<>();

    static {
        STATUSES.put(OrderStatusCode.CREATED, "Created");
        STATUSES.put(OrderStatusCode.PENDING_SUBMIT, "Pending submit");
        STATUSES.put(OrderStatusCode.PENDING_KITCHEN_REVIEW, "Pending kitchen review");
        STATUSES.put(OrderStatusCode.PENDING_PAYMENT, "Pending payment");
        STATUSES.put(OrderStatusCode.PREPARING, "Preparing");
        STATUSES.put(OrderStatusCode.OUT_FOR_DELIVERY, "Out for delivery");
        STATUSES.put(OrderStatusCode.COMPLETED, "Completed");
        STATUSES.put(OrderStatusCode.REJECTED_AUTO, "Rejected automatically");
        STATUSES.put(OrderStatusCode.REJECTED_KITCHEN, "Rejected by kitchen");
        STATUSES.put(OrderStatusCode.REJECTED_PAYMENT, "Rejected by cashier");
        STATUSES.put(OrderStatusCode.CANCELLED, "Cancelled");
    }

    @Override
    public void run(String... args) {
        STATUSES.forEach((status, name) -> orderStatusRepo.findByCode(status.name())
                .orElseGet(() -> orderStatusRepo.save(
                        new OrderStatus(null, status.name(), name, new ArrayList<>()))));
    }
}
