package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    // The ordering is part of the API contract (list endpoints come back by ID ASC).
    List<User> findAllByOrderByIdAsc();

    // Username is a unique column; this is what a login/registration flow needs.
    @EntityGraph(attributePaths = "roles")
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);

}
