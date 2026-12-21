package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface ProductRepo extends JpaRepository<Product, Long> {

    // Used by RestaurantHelper before deleting a category (FK would fail otherwise).
    boolean existsByCategoryId(Long categoryId);

    // Name is a unique column: checked before insert / on partial update.
    // The Map is converted to the same JSON text that is stored in the column.
    boolean existsByName(Map<String, String> name);

    boolean existsByNameAndIdNot(Map<String, String> name, Long id);

    // "categoryId" is the property path Product.category.id; the ordering is part
    // of the API contract (list endpoints come back by ID ASC).
    Page<Product> findByCategoryIdOrderByIdAsc(Long categoryId, Pageable pageable);

    // The localized values live inside the JSON text, so a plain LIKE on the raw
    // column matches any language without needing JSON_VALUE (and it still works
    // for legacy rows that hold a plain string).
    @Query(value = """
            select * from PRODUCT
            where lower(NAME) like lower('%' || :key || '%')
               or lower(DESCRIPTION) like lower('%' || :key || '%')
            """,
            countQuery = """
            select count(*) from PRODUCT
            where lower(NAME) like lower('%' || :key || '%')
               or lower(DESCRIPTION) like lower('%' || :key || '%')
            """,
            nativeQuery = true)
    Page<Product> search(@Param("key") String key, Pageable pageable);
}
