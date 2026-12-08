package com.restauranttablereservationapi.restaurantmanagementsystem.repo;

import com.restauranttablereservationapi.restaurantmanagementsystem.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepo extends JpaRepository<Order, Long> {

    // orderRef is generated on creation and is a unique column, so the service
    // checks it before insert.
    boolean existsByOrderRef(String orderRef);

    Optional<Order> findByOrderRef(String orderRef);

    // Workflow link: the validation worker and the task endpoints resolve the
    // order from the Camunda instance key stored at start.
    Optional<Order> findByProcessInstanceKey(Long processInstanceKey);

    // Customer history, newest first.
    Page<Order> findByUserIdOrderByIdDesc(Long userId, Pageable pageable);

    // Task lists per role (e.g. every order waiting for the kitchen): the
    // underscore keeps "orderStatus.code" unambiguous for the parser.
    Page<Order> findByOrderStatus_CodeOrderByIdDesc(String code, Pageable pageable);

    // A role can own several statuses (e.g. KITCHEN owns PENDING_KITCHEN_REVIEW
    // and PREPARING), so the role-based task list filters with IN.
    Page<Order> findByOrderStatus_CodeInOrderByIdDesc(List<String> codes, Pageable pageable);

    @Query("""
        select o from Order o
            where o.orderStatus.code in :codes
                    order by o.id desc
    """
    )
    Page<Order> findOrdersByCodes(@Param("codes") List<String> codes,
                                  Pageable pageable);
    // Detail view: fetch the lines and their products in one query instead of
    // relying on lazy loads outside the mapper call.
    @EntityGraph(attributePaths = {"orderItems", "orderItems.product", "orderStatus", "user"})
    Optional<Order> findWithItemsById(Long id);
}
