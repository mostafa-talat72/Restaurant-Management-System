package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderStatusCode;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.OrderStatusRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.RoleRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Fills the ROLE <-> ORDER_STATUS join table (order_status_role) after the role
// and status rows exist. OrderStatus.roles is the owning side (Role.orderStatuses
// is mappedBy), so the link is written by updating the status side.
//
// This is the source of truth for which role sees which statuses in the filtered
// order lists. Change the map below if the business rules change; the seeder is
// idempotent, so restarts do not duplicate links.
@Component
@Order(3)
@RequiredArgsConstructor
public class RoleOrderStatusSeeder implements CommandLineRunner {

    private final RoleRepo roleRepo;
    private final OrderStatusRepo orderStatusRepo;

    private static final Map<RoleEnum, List<OrderStatusCode>> ROLE_STATUSES = new LinkedHashMap<>();

    static {
        // ADMIN can read every status (the service also short-circuits ADMIN to
        // "all", this just keeps the DB mapping self-describing).
        ROLE_STATUSES.put(RoleEnum.ADMIN, List.of(OrderStatusCode.values()));

        // CUSTOMER reads only their own orders through /my-orders, so no row here.
        ROLE_STATUSES.put(RoleEnum.CUSTOMER, List.of());

        ROLE_STATUSES.put(RoleEnum.CASHIER, List.of(
                OrderStatusCode.PENDING_PAYMENT,
                OrderStatusCode.REJECTED_PAYMENT
        ));

        ROLE_STATUSES.put(RoleEnum.KITCHEN, List.of(
                OrderStatusCode.PENDING_KITCHEN_REVIEW,
                OrderStatusCode.PREPARING,
                OrderStatusCode.REJECTED_KITCHEN
        ));

        ROLE_STATUSES.put(RoleEnum.DELIVERY, List.of(
                OrderStatusCode.OUT_FOR_DELIVERY
        ));
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, Role> rolesByCode = new LinkedHashMap<>();
        roleRepo.findAllByOrderByIdAsc().forEach(role -> rolesByCode.put(role.getCode(), role));

        Map<String, OrderStatus> statusesByCode = new LinkedHashMap<>();
        orderStatusRepo.findAllByOrderByIdAsc()
                .forEach(status -> statusesByCode.put(status.getCode(), status));

        ROLE_STATUSES.forEach((roleEnum, statusCodes) -> {
            Role role = rolesByCode.get(roleEnum.name());
            if (role == null) {
                return;
            }

            for (OrderStatusCode statusCode : statusCodes) {
                OrderStatus status = statusesByCode.get(statusCode.name());
                if (status == null) {
                    continue;
                }

                if (status.getRoles() == null) {
                    status.setRoles(new ArrayList<>());
                }

                boolean alreadyLinked = status.getRoles().stream()
                        .anyMatch(linkedRole -> roleEnum.name().equals(linkedRole.getCode()));

                if (!alreadyLinked) {
                    status.getRoles().add(role);
                }
            }
        });

        // Dirty checking on the owning side persists the new join rows.
        orderStatusRepo.saveAll(statusesByCode.values());
    }
}
