package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Chef;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.ChefRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

// Default chefs (bilingual), inserted on startup only while the table is empty.
// Source data: final-project-911/sqlfiles/3.Chefs.sql.
@Component
@Order(10)
@RequiredArgsConstructor
public class ChefSeeder implements CommandLineRunner {

    private final ChefRepo chefRepo;

    private record SeedChef(String logoPath, String nameEn, String nameAr,
                            String facebookLink, String instagramLink, String twitterLink,
                            String specialtyEn, String specialtyAr) {
    }

    private static final List<SeedChef> SEED_CHEFS = List.of(
            new SeedChef("team-1.jpg", "Ahmed moahmed", "أحمد محمد", "https://facebook.com/chef1", "https://instagram.com/chef1", "https://twitter.com/chef1", "Pizza", "بيتزا"),
            new SeedChef("team-2.jpg", "Osama Alem", "أسامة عالم", "https://facebook.com/chef2", "https://instagram.com/chef2", "https://twitter.com/chef2", "Chicken shawarma", "شاورما دجاج"),
            new SeedChef("team-3.jpg", "Ayman ali", "أيمن علي", "https://facebook.com/chef3", "https://instagram.com/chef3", "https://twitter.com/chef3", "Burger", "برجر"),
            new SeedChef("team-4.jpg", "Nasser Karim", "ناصر كريم", "https://facebook.com/chef4", "https://instagram.com/chef4", "https://twitter.com/chef4", "Candies", "حلويات")
    );

    @Override
    public void run(String... args) {
        if (chefRepo.count() > 0) {
            return;
        }
        for (SeedChef seed : SEED_CHEFS) {
            chefRepo.save(new Chef(null,
                    Map.of("en", seed.nameEn(), "ar", seed.nameAr()),
                    seed.logoPath(), seed.facebookLink(), seed.instagramLink(),
                    seed.twitterLink(),
                    Map.of("en", seed.specialtyEn(), "ar", seed.specialtyAr())));
        }
    }
}
