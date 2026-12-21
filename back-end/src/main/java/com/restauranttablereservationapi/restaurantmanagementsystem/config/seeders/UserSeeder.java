package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.helper.RoleEnum;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.User;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.RoleRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

// USERS has no seed source, so one test account per role is inserted on startup
// (same pattern as RoleSeeder). An existing username is left untouched, so a
// password changed later survives restarts. Passwords are written here in clear
// text for local testing only and stored BCrypt-hashed like any signup.
@Component
@Order(4)
@RequiredArgsConstructor
public class UserSeeder implements CommandLineRunner {

    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final PasswordEncoder passwordEncoder;

    private record SeedUser(String username, String password, RoleEnum role) {
    }

    private static final List<SeedUser> SEED_USERS = List.of(
            new SeedUser("test_admin", "Admin123", RoleEnum.ADMIN),
            new SeedUser("test_cashier", "Cashier123", RoleEnum.CASHIER),
            new SeedUser("test_kitchen", "Kitchen123", RoleEnum.KITCHEN),
            new SeedUser("test_delivery", "Delivery123", RoleEnum.DELIVERY),
            new SeedUser("test_customer", "Customer123", RoleEnum.CUSTOMER)
    );

    @Override
    public void run(String... args) {
        for (SeedUser seedUser : SEED_USERS) {
            if (userRepo.existsByUsername(seedUser.username())) {
                continue;
            }

            // RoleSeeder (@Order(1)) runs first, so the role row is there; if one
            // is missing anyway, skip the account instead of failing startup.
            roleRepo.findByCode(seedUser.role().name())
                    .ifPresent(role -> userRepo.save(new User(
                            null,
                            seedUser.username(),
                            passwordEncoder.encode(seedUser.password()),
                            null,
                            List.of(role))));
        }
    }
}
