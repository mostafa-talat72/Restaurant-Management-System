package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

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
    // the key is the code and the value is the localized label stored in the row.
    private static final Map<OrderStatusCode, Map<String, String>> STATUSES =
            new LinkedHashMap<>();

    static {
        STATUSES.put(OrderStatusCode.CREATED,
                Map.of("en", "Created", "ar", "تم الإنشاء"));
        STATUSES.put(OrderStatusCode.PENDING_SUBMIT,
                Map.of("en", "Pending submit", "ar", "بانتظار الإرسال"));
        STATUSES.put(OrderStatusCode.PENDING_KITCHEN_REVIEW,
                Map.of("en", "Pending kitchen review", "ar", "بانتظار مراجعة المطبخ"));
        STATUSES.put(OrderStatusCode.PENDING_PAYMENT,
                Map.of("en", "Pending payment", "ar", "بانتظار الدفع"));
        STATUSES.put(OrderStatusCode.PREPARING,
                Map.of("en", "Preparing", "ar", "قيد التحضير"));
        STATUSES.put(OrderStatusCode.OUT_FOR_DELIVERY,
                Map.of("en", "Out for delivery", "ar", "قيد التوصيل"));
        STATUSES.put(OrderStatusCode.COMPLETED,
                Map.of("en", "Completed", "ar", "مكتمل"));
        STATUSES.put(OrderStatusCode.REJECTED_AUTO,
                Map.of("en", "Rejected automatically", "ar", "مرفوض تلقائياً"));
        STATUSES.put(OrderStatusCode.REJECTED_KITCHEN,
                Map.of("en", "Rejected by kitchen", "ar", "مرفوض من المطبخ"));
        STATUSES.put(OrderStatusCode.REJECTED_PAYMENT,
                Map.of("en", "Rejected by cashier", "ar", "مرفوض من الكاشير"));
        STATUSES.put(OrderStatusCode.CANCELLED,
                Map.of("en", "Cancelled", "ar", "ملغي"));
    }

    @Override
    public void run(String... args) {
        STATUSES.forEach((status, name) -> orderStatusRepo.findByCode(status.name())
                .orElseGet(() -> orderStatusRepo.save(
                        new OrderStatus(null, status.name(), name, new ArrayList<>()))));
    }
}
