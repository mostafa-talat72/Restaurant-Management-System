package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Check;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

// One customer order. Table is ORDERS (not ORDER) because ORDER is an Oracle
// reserved word. processInstanceKey links the row to the Camunda instance that
// runs orderRequestProcessId, so task endpoints can resolve the order from it.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ORDERS")
@EntityListeners(AuditingEntityListener.class)
@Check(constraints = "TOTAL_QUANTITY >= 1 AND TOTAL_PRICE >= 0")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ManyToOne, not OneToOne: one customer places many orders.
    @NotNull(message = "{order.user.required}")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Attached on the inverse side; saving the order cascades every line.
    @Size(min = 1, message = "{order.items.required}")
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    // Status is a DB row (no enum): the service picks it by code from ORDER_STATUS.
    @NotNull(message = "{order.orderStatus.required}")
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", nullable = false)
    private OrderStatus orderStatus;

    @NotNull(message = "{order.totalQuantity.required}")
    @Min(value = 1, message = "{order.totalQuantity.min}")
    @Column(nullable = false)
    private Integer totalQuantity;

    @NotNull(message = "{order.totalPrice.required}")
    @Digits(integer = 8, fraction = 2, message = "{order.totalPrice.digits}")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    // Human/business reference generated on creation; unique column so the
    // service can reject duplicates with a 400 instead of ORA-00001.
    @NotBlank(message = "{order.ref.required}")
    @Size(max = 50, message = "{order.ref.size}")
    @Column(nullable = false, unique = true, length = 50)
    private String orderRef;

    // Nullable because the row is saved before the process starts; unique so one
    // engine instance can never be attached to two orders (Oracle allows many NULLs).
    @Column(name = "process_instance_key", unique = true)
    private Long processInstanceKey;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Date createdAt;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private String createdBy;

    // No insertable=false: auditing also sets these on creation, and excluding
    // them from the INSERT would write NULL into a NOT NULL column.
    @LastModifiedDate
    @Column(nullable = false)
    private Date updatedAt;

    @LastModifiedBy
    @Column(nullable = false)
    private String updatedBy;

    @PrePersist
    void prePersist() {
        Date now = new Date();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = new Date();
    }
}
