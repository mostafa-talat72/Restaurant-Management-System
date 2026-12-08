package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.OrderStatus;
import com.restauranttablereservationapi.restaurantmanagementsystem.model.Role;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepo extends JpaRepository<Role, Long> {

    // The role response includes its status list, so load it with the role.
    @EntityGraph(attributePaths = "orderStatuses")
    List<Role> findAllByOrderByIdAsc();

    // Bulk lookup for User.roleIds; ordering keeps the join list deterministic.
    List<Role> findAllByIdInOrderByIdAsc(List<Long> ids);

    // Code is a unique column and is the value used to grant authorities.
    Optional<Role> findByCode(String code);

    // Detail lookup that also initializes the status mapping for RoleDTO.
    @EntityGraph(attributePaths = "orderStatuses")
    Optional<Role> findWithOrderStatusesById(Long id);

    // Direct status lookup for order filtering by one or more role codes.
    @Query("""
            select distinct os
            from Role r
            join r.orderStatuses os
            where r.code in :roleCodes
            order by os.id
            """)
    List<OrderStatus> findOrderStatusesByRoleCodes(@Param("roleCodes") List<String> roleCodes);

    boolean existsByCode(String code);
}
