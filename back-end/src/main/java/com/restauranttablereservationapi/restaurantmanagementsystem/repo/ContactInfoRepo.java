package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.ContactInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactInfoRepo extends JpaRepository<ContactInfo, Long> {

    // The ordering is part of the API contract (list endpoints come back by ID ASC).
    List<ContactInfo> findAllByOrderByIdAsc();

    // Email is a unique column: checked before insert.
    boolean existsByEmail(String email);
}
