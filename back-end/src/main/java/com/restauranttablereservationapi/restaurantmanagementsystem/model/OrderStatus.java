package com.restauranttablereservationapi.restaurantmanagementsystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Lookup table for the order lifecycle. No enum on purpose: the rows live in the
// DB (seeded by OrderStatusSeeder) and services reference them by code.
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ORDER_STATUS")
public class OrderStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{orderStatus.code.required}")
    @Size(max = 50, message = "{orderStatus.code.size}")
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Size(max = 100, message = "{orderStatus.name.size}")
    @Column(length = 100)
    private String name;

    @ManyToMany
    @JoinTable(
            name = "order_status_role",
            joinColumns = @JoinColumn(name = "order_status_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {"order_status_id", "role_id"}
            )
    )
    private List<Role> roles;
}
