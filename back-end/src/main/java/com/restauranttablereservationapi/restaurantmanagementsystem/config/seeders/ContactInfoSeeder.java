package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.ContactInfo;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ContactInfoRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

// CONTACT_INFO has no seed source, so a couple of demo messages are inserted on
// startup (same pattern as RoleSeeder). Email is unique in the table, so an
// existing address is left untouched and restarts stay idempotent.
@Component
@Order(6)
@RequiredArgsConstructor
public class ContactInfoSeeder implements CommandLineRunner {

    private final ContactInfoRepo contactInfoRepo;

    private record SeedContact(String email,
                               Map<String, String> subject,
                               Map<String, String> message) {
    }

    private static final List<SeedContact> SEED_CONTACTS = List.of(
            new SeedContact("support@restaurant.local",
                    Map.of("en", "Reservation question", "ar", "استفسار عن حجز"),
                    Map.of("en", "Do you have a table for two tonight?",
                            "ar", "هل يوجد طاولة لشخصين الليلة؟")),
            new SeedContact("feedback@restaurant.local",
                    Map.of("en", "Feedback", "ar", "ملاحظات"),
                    Map.of("en", "The burger was great, thank you!",
                            "ar", "البرجر كان رائعاً، شكراً!"))
    );

    @Override
    public void run(String... args) {
        for (SeedContact seedContact : SEED_CONTACTS) {
            if (contactInfoRepo.existsByEmail(seedContact.email())) {
                continue;
            }

            contactInfoRepo.save(new ContactInfo(
                    null,
                    seedContact.email(),
                    seedContact.subject(),
                    seedContact.message()));
        }
    }
}
