package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductStatusRepo extends JpaRepository<ProductStatus, Long> {

    // Code is the stable business value used by services and by the seeder.
    Optional<ProductStatus> findByCode(String code);

    boolean existsByCode(String code);

    // Lookup endpoints return them in seed order.
    List<ProductStatus> findAllByOrderByIdAsc();
}
