package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Map;

// Derived queries are parsed at startup, so a renamed property fails fast.
@Repository
public interface CategoryRepo extends JpaRepository<Category, Long> {

    // Name is a unique column: checked before insert. The Map is converted to
    // the same JSON text that is stored in the column.
    boolean existsByName(Map<String, String> name);

    // Same check for update, excluding the row being edited.
    boolean existsByNameAndIdNot(Map<String, String> name, Long id);

}
