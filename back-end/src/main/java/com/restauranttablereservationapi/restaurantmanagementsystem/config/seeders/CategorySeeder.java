package com.restauranttablereservationapi.restaurantmanagementsystem.config.seeders;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Category;
import com.restauranttablereservationapi.restaurantmanagementsystem.repo.CategoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

// Default menu categories (bilingual), same pattern as RoleSeeder: inserted on
// startup only while the table is empty, so manual edits in the DB survive
// restarts. Source data: final-project-911/sqlfiles/1.Categories.sql.
@Component
@Order(7)
@RequiredArgsConstructor
public class CategorySeeder implements CommandLineRunner {

    private final CategoryRepo categoryRepo;

    private record SeedCategory(String logo, String nameEn, String nameAr, String flag) {
    }

    private static final List<SeedCategory> SEED_CATEGORIES = List.of(
            new SeedCategory("fa fa-hamburger", "Foods", "أطعمة", "Special"),
            new SeedCategory("fa fa-pizza-slice", "Fast Food", "وجبات سريعة", "Special"),
            new SeedCategory("fa fa-utensils", "Other Foods", "أطعمة أخرى", "Lovely"),
            new SeedCategory("fa fa-ice-cream", "Cold Drinks", "مشروبات باردة", "Lovely"),
            new SeedCategory("fa fa-coffee", "Hot Drinks", "مشروبات ساخنة", "Lovely"),
            new SeedCategory("fa fa-birthday-cake", "Sweets", "حلويات", "Lovely")
    );

    @Override
    public void run(String... args) {
        if (categoryRepo.count() > 0) {
            return;
        }
        for (SeedCategory seed : SEED_CATEGORIES) {
            categoryRepo.save(new Category(null,
                    Map.of("en", seed.nameEn(), "ar", seed.nameAr()),
                    seed.logo(), seed.flag(), null));
        }
    }
}
