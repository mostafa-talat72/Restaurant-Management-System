package com.restauranttablereservationapi.restaurantmanagementsystem.config;

import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.RoleRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

// ROLE has no endpoint to create rows, so the two codes from RoleEnum are seeded
// on startup. ddl-auto=create recreates the table each run, which makes this the
// only reliable source for the ADMIN/USER rows signup depends on.
@Component
@Order(1)
@RequiredArgsConstructor
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepo roleRepo;

    @Override
    public void run(String... args) {
        for (RoleEnum roleEnum : RoleEnum.values()) {
            roleRepo.findByCode(roleEnum.name())
                    .orElseGet(() -> roleRepo.save(
                            new Role(null, roleEnum.name(), roleEnum.name(), null, new ArrayList<>())));
        }
    }
}
