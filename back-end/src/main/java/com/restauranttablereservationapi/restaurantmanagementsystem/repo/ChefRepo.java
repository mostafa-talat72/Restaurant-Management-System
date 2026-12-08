package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Chef;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChefRepo extends JpaRepository<Chef, Long> {

    // The ordering is part of the API contract (list endpoints come back by ID ASC).
    List<Chef> findAllByOrderByIdAsc();

    // The three links are unique columns, so a duplicate would only surface as an
    // ORA-00001 at flush time; these let the service reject it with a clear message.
    boolean existsByFacebookLink(String facebookLink);

    boolean existsByInstagramLink(String instagramLink);

    boolean existsByTwitterLink(String twitterLink);

    boolean existsByFacebookLinkAndIdNot(String facebookLink, Long id);

    boolean existsByInstagramLinkAndIdNot(String instagramLink, Long id);

    boolean existsByTwitterLinkAndIdNot(String twitterLink, Long id);
}
