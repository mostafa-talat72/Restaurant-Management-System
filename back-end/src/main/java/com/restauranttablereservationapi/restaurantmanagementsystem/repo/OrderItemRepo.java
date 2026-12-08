package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepo extends JpaRepository<OrderItem, Long> {

    // Lines of one order in a stable order; deletions go through the Order
    // cascade, this is for reads/recalculation.
    List<OrderItem> findByOrderIdOrderByIdAsc(Long orderId);
}
