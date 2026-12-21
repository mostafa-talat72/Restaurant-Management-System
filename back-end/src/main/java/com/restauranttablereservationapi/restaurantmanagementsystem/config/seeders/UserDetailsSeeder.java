package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.UserDetails;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.UserDetailsRepo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

// One profile per seeded test user (same pattern as UserSeeder, which runs
// first at @Order(4)). A user who already has a profile row is left untouched,
// so manual edits in the DB survive restarts.
@Component
@Order(5)
@RequiredArgsConstructor
public class UserDetailsSeeder implements CommandLineRunner {

    private final UserRepo userRepo;
    private final UserDetailsRepo userDetailsRepo;

    private record SeedProfile(String username,
                               Map<String, String> name,
                               Integer age,
                               String phoneNumber,
                               Map<String, String> address) {
    }

    private static final List<SeedProfile> SEED_PROFILES = List.of(
            new SeedProfile("test_admin",
                    Map.of("en", "System Admin", "ar", "مدير النظام"),
                    35, "+201000000001",
                    Map.of("en", "1 Main Street, Cairo", "ar", "١ شارع التحرير، القاهرة")),
            new SeedProfile("test_cashier",
                    Map.of("en", "Cashier Samy", "ar", "سامي الكاشير"),
                    28, "+201000000002",
                    Map.of("en", "2 Nile Street, Giza", "ar", "٢ شارع النيل، الجيزة")),
            new SeedProfile("test_kitchen",
                    Map.of("en", "Chef Omar", "ar", "الشيف عمر"),
                    40, "+201000000003",
                    Map.of("en", "3 Palm Avenue, Alexandria", "ar", "٣ شارع النخيل، الإسكندرية")),
            new SeedProfile("test_delivery",
                    Map.of("en", "Delivery Karim", "ar", "كريم التوصيل"),
                    26, "+201000000004",
                    Map.of("en", "4 Sea Road, Mansoura", "ar", "٤ طريق البحر، المنصورة")),
            new SeedProfile("test_customer",
                    Map.of("en", "Customer Mona", "ar", "منى العميلة"),
                    30, "+201000000005",
                    Map.of("en", "5 Garden Lane, Tanta", "ar", "٥ حارة الجنينة، طنطا"))
    );

    @Override
    public void run(String... args) {
        for (SeedProfile seedProfile : SEED_PROFILES) {
            userRepo.findByUsername(seedProfile.username())
                    .filter(user -> !userDetailsRepo.existsByUserId(user.getId())
                            && !userDetailsRepo.existsByPhoneNumber(seedProfile.phoneNumber()))
                    .ifPresent(user -> userDetailsRepo.save(new UserDetails(
                            null,
                            seedProfile.name(),
                            seedProfile.age(),
                            seedProfile.phoneNumber(),
                            seedProfile.address(),
                            user)));
        }
    }
}
