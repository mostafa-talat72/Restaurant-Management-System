package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long> {

    // Used by RestaurantHelper before deleting a category (FK would fail otherwise).
    boolean existsByCategoryId(Long categoryId);

    // Name is a unique column: checked before insert / on partial update.
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    // "categoryId" is the property path Product.category.id; the ordering is part
    // of the API contract (list endpoints come back by ID ASC).
    Page<Product> findByCategoryIdOrderByIdAsc(Long categoryId, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByIdAsc(String name, String description, Pageable pageable);
}
