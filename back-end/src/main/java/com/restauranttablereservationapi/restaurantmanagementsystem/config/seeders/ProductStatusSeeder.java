package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.ProductStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ProductStatusRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

// Same pattern as OrderStatusSeeder: PRODUCT_STATUS has no create endpoint, so
// the ACTIVE/INACTIVE rows are seeded on startup. Existing codes are left
// untouched, so restarts are idempotent and manual edits survive. Runs before
// ProductSeeder (@Order(9)) so seeded products can be linked to ACTIVE.
@Component
@Order(8)
@RequiredArgsConstructor
public class ProductStatusSeeder implements CommandLineRunner {

    private final ProductStatusRepo productStatusRepo;

    private static final Map<String, Map<String, String>> STATUSES = new LinkedHashMap<>();

    static {
        STATUSES.put("ACTIVE", Map.of("en", "Active", "ar", "نشط"));
        STATUSES.put("INACTIVE", Map.of("en", "Inactive", "ar", "غير نشط"));
    }

    @Override
    public void run(String... args) {
        STATUSES.forEach((code, name) -> productStatusRepo.findByCode(code)
                .orElseGet(() -> productStatusRepo.save(
                        new ProductStatus(null, code, name, null))));
    }
}
