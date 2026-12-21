package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.RoleRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

// ROLE has no endpoint to create rows, so the codes from RoleEnum are seeded
// on startup. ddl-auto=create recreates the table each run, which makes this the
// only reliable source for the ADMIN/USER rows signup depends on.
@Component
@Order(1)
@RequiredArgsConstructor
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepo roleRepo;

    // Display label per role code; "code" itself stays the stable enum name.
    private static final Map<RoleEnum, Map<String, String>> ROLE_NAMES =
            new LinkedHashMap<>();

    static {
        ROLE_NAMES.put(RoleEnum.ADMIN,
                Map.of("en", "Administrator", "ar", "مدير"));
        ROLE_NAMES.put(RoleEnum.CUSTOMER,
                Map.of("en", "Customer", "ar", "عميل"));
        ROLE_NAMES.put(RoleEnum.CASHIER,
                Map.of("en", "Cashier", "ar", "كاشير"));
        ROLE_NAMES.put(RoleEnum.KITCHEN,
                Map.of("en", "Kitchen", "ar", "المطبخ"));
        ROLE_NAMES.put(RoleEnum.DELIVERY,
                Map.of("en", "Delivery", "ar", "التوصيل"));
    }

    @Override
    public void run(String... args) {
        for (RoleEnum roleEnum : RoleEnum.values()) {
            roleRepo.findByCode(roleEnum.name())
                    .orElseGet(() -> roleRepo.save(
                            new Role(null, roleEnum.name(),
                                    ROLE_NAMES.get(roleEnum), null,
                                    new ArrayList<>())));
        }
    }
}
