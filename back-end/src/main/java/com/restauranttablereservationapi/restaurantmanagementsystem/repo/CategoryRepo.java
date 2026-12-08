package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Derived queries are parsed at startup, so a renamed property fails fast.
@Repository
public interface CategoryRepo extends JpaRepository<Category, Long> {

    // Name is a unique column: checked before insert.
    public boolean existsByName(String name);

    // Same check for update, excluding the row being edited.
    public boolean existsByNameAndIdNot(String name, Long id);

}
